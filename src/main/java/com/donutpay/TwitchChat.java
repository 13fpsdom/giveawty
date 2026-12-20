package com.donutpay;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;

/**
 * Read-only Twitch chat. Uses Twitch's documented anonymous IRC login ("justinfan" nick),
 * so no account, token or OAuth is needed. It can only READ chat, never post.
 */
final class TwitchChat {
    enum State { DISCONNECTED, CONNECTING, CONNECTED, ERROR }

    record Msg(String login, String display, String text, int rgb, long ms) {
    }

    private static final String URL = "wss://irc-ws.chat.twitch.tv:443";
    private static final Pattern LINK = Pattern.compile(
        "(?i)^(?:https?://)?(?:www\\.|m\\.|go\\.)?twitch\\.tv/(?:popout/)?([a-z0-9_]{3,25})(?:[/?#].*)?$");
    private static final Pattern NAME = Pattern.compile("^@?([A-Za-z0-9_]{3,25})$");
    private static final int MAX_LOG = 150;
    private static final int MAX_ATTEMPTS = 6;
    private static final int[] PALETTE = {0xFF4A4A, 0x4A90FF, 0x2EC866, 0xB22222, 0xFF7F50, 0x9ACD32, 0xFF8C1A, 0xDAA520, 0x5F9EA0, 0x1E90FF, 0xFF69B4, 0x8A2BE2, 0x00FF7F};

    private static final Object LOCK = new Object();
    private static final Deque<Msg> LOG = new ArrayDeque<>();
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final AtomicInteger ATTEMPTS = new AtomicInteger();
    private static final ScheduledExecutorService SCHED = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "donutpay-twitch");
        t.setDaemon(true);
        return t;
    });

    private static volatile WebSocket socket;
    private static volatile int generation;
    private static volatile boolean wanted;
    private static volatile State state = State.DISCONNECTED;
    private static volatile String channel = "";
    private static volatile String status = "Not connected";

    private TwitchChat() {
    }

    /** Accepts a twitch.tv link, popout link, "@name" or plain channel name. Returns lower-case channel or null. */
    static String parseChannel(String input) {
        if (input == null) {
            return null;
        }
        String s = input.trim();
        if (s.isEmpty()) {
            return null;
        }
        Matcher m = LINK.matcher(s);
        if (m.matches()) {
            return m.group(1).toLowerCase(Locale.ROOT);
        }
        m = NAME.matcher(s);
        if (m.matches()) {
            return m.group(1).toLowerCase(Locale.ROOT);
        }
        return null;
    }

    static synchronized void connect(String input) {
        String ch = parseChannel(input);
        if (ch == null) {
            teardown();
            state = State.ERROR;
            status = input != null && input.toLowerCase(Locale.ROOT).contains("youtu")
                ? "Only Twitch links are supported (YouTube chat is not)."
                : "Not a valid Twitch link or channel name.";
            return;
        }
        teardown();
        wanted = true;
        channel = ch;
        state = State.CONNECTING;
        status = "Connecting to #" + ch + "...";
        ATTEMPTS.set(0);
        synchronized (LOCK) {
            LOG.clear();
        }
        DonutPayConfig c = DonutPayConfig.get();
        c.twitchChannel = ch;
        DonutPayConfig.save();
        open(ch, ++generation);
    }

    static synchronized void disconnect() {
        teardown();
        wanted = false;
        state = State.DISCONNECTED;
        status = "Not connected";
    }

    private static void teardown() {
        wanted = false;
        generation++;
        WebSocket ws = socket;
        socket = null;
        if (ws != null) {
            try {
                ws.abort();
            } catch (RuntimeException ignored) {
                // already closed
            }
        }
    }

    static State state() {
        return state;
    }

    static String channel() {
        return channel;
    }

    static String status() {
        return status;
    }

    static boolean active() {
        return state == State.CONNECTED || state == State.CONNECTING;
    }

    /** Newest-last copy of the most recent messages. */
    static List<Msg> recent(int n) {
        synchronized (LOCK) {
            List<Msg> all = new ArrayList<>(LOG);
            int from = Math.max(0, all.size() - n);
            return all.subList(from, all.size());
        }
    }

    // ---------------------------------------------------------------- internals

    private static void open(String ch, int gen) {
        Listener l = new Listener(ch, gen);
        HTTP.newWebSocketBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .buildAsync(URI.create(URL), l)
            .whenComplete((ws, ex) -> {
                if (ex != null) {
                    retry(ch, gen, ex.getMessage() == null ? ex.toString() : ex.getMessage());
                } else if (gen == generation && wanted) {
                    socket = ws;
                } else {
                    ws.abort();
                }
            });
    }

    private static void retry(String ch, int gen, String why) {
        if (gen != generation || !wanted) {
            return;
        }
        int attempt = ATTEMPTS.incrementAndGet();
        if (attempt >= MAX_ATTEMPTS) {
            state = State.ERROR;
            status = "Could not connect: " + (why == null ? "unknown error" : why);
            wanted = false;
            return;
        }
        state = State.CONNECTING;
        status = "Reconnecting (" + attempt + "/" + MAX_ATTEMPTS + ")...";
        long delay = Math.min(30, 2L << attempt);
        SCHED.schedule(() -> {
            if (gen == generation && wanted) {
                open(ch, gen);
            }
        }, delay, TimeUnit.SECONDS);
    }

    private static final class Listener implements WebSocket.Listener {
        private final String ch;
        private final int gen;
        private final StringBuilder buf = new StringBuilder();
        private CompletableFuture<?> tail = CompletableFuture.completedFuture(null);

        Listener(String ch, int gen) {
            this.ch = ch;
            this.gen = gen;
        }

        synchronized void send(WebSocket ws, String line) {
            tail = tail.handle((a, b) -> null).thenCompose(x -> ws.sendText(line, true));
        }

        @Override
        public void onOpen(WebSocket ws) {
            send(ws, "PASS SCHMOOPIIE");
            send(ws, "NICK justinfan" + (10000 + new Random().nextInt(80000)));
            send(ws, "CAP REQ :twitch.tv/tags twitch.tv/commands");
            send(ws, "JOIN #" + ch);
            ws.request(1);
        }

        @Override
        public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
            buf.append(data);
            if (last) {
                String all = buf.toString();
                buf.setLength(0);
                if (gen == generation) {
                    for (String line : all.split("\r?\n")) {
                        if (!line.isEmpty()) {
                            try {
                                handle(line, this, ws, ch);
                            } catch (RuntimeException e) {
                                // never let one malformed line kill the connection
                            }
                        }
                    }
                }
            }
            ws.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket ws, int code, String reason) {
            retry(ch, gen, "connection closed");
            return null;
        }

        @Override
        public void onError(WebSocket ws, Throwable error) {
            retry(ch, gen, error == null ? "error" : error.getMessage());
        }
    }

    private static void handle(String line, Listener l, WebSocket ws, String ch) {
        Map<String, String> tags = new HashMap<>();
        if (line.startsWith("@")) {
            int sp = line.indexOf(' ');
            if (sp < 0) {
                return;
            }
            for (String kv : line.substring(1, sp).split(";")) {
                int eq = kv.indexOf('=');
                if (eq > 0) {
                    tags.put(kv.substring(0, eq), kv.substring(eq + 1));
                }
            }
            line = line.substring(sp + 1);
        }
        if (line.startsWith("PING")) {
            l.send(ws, "PONG :tmi.twitch.tv");
            return;
        }
        if (line.contains(" 001 ")) {
            ATTEMPTS.set(0);
            state = State.CONNECTED;
            status = "Connected to #" + ch;
            return;
        }
        if (line.contains(" RECONNECT")) {
            ws.abort();
            retry(ch, generation, "Twitch asked to reconnect");
            return;
        }
        int pm = line.indexOf(" PRIVMSG #");
        if (pm < 0 || !line.startsWith(":")) {
            return;
        }
        int bang = line.indexOf('!');
        int colon = line.indexOf(" :", pm);
        if (bang < 1 || colon < 0) {
            return;
        }
        String login = line.substring(1, bang).toLowerCase(Locale.ROOT);
        String text = line.substring(colon + 2);
        if (text.startsWith("\u0001ACTION ")) {
            text = text.substring(8).replace("\u0001", "");
        }
        String display = tags.getOrDefault("display-name", "");
        display = display.isEmpty() ? login : display.replace("\\s", " ");
        int rgb = colorOf(tags.get("color"), login);
        Msg m = new Msg(login, display, text, rgb, System.currentTimeMillis());
        synchronized (LOCK) {
            LOG.addLast(m);
            while (LOG.size() > MAX_LOG) {
                LOG.removeFirst();
            }
        }
        Minecraft.getInstance().execute(() -> Giveaway.onChat(m));
    }

    private static int colorOf(String tag, String login) {
        if (tag != null && tag.length() == 7 && tag.charAt(0) == '#') {
            try {
                return Integer.parseInt(tag.substring(1), 16);
            } catch (NumberFormatException ignored) {
                // fall through
            }
        }
        return PALETTE[Math.floorMod(login.hashCode(), PALETTE.length)];
    }
}

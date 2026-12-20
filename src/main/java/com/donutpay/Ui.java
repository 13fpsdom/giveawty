/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.client.gui.components.AbstractWidget
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.narration.NarrationElementOutput
 *  net.minecraft.client.input.MouseButtonEvent
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import com.donutpay.Gfx;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

final class Ui {
    static final String[] PALETTE = new String[]{"#FFFFFF", "#FF4040", "#FF8A00", "#FFA500", "#FFD700", "#7CFF3A", "#00E676", "#00E5FF", "#3D8BFF", "#B26BFF", "#FF5FD2", "#9E9E9E", "#000000"};
    static float globalAlpha = 1.0f;
    private static final List<Runnable> LATER = new ArrayList<Runnable>();

    private Ui() {
    }

    static void later(Runnable r) {
        LATER.add(r);
    }

    static void runLater() {
        if (LATER.isEmpty()) {
            return;
        }
        ArrayList<Runnable> copy = new ArrayList<Runnable>(LATER);
        LATER.clear();
        for (Runnable r : copy) {
            r.run();
        }
    }

    static float easeOut(float x) {
        x = Mth.clamp((float)x, (float)0.0f, (float)1.0f);
        float k = 1.0f - x;
        return 1.0f - k * k * k;
    }

    static float easeOutBack(float x) {
        x = Mth.clamp((float)x, (float)0.0f, (float)1.0f);
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        return 1.0f + c3 * (float)Math.pow(x - 1.0f, 3.0) + c1 * (float)Math.pow(x - 1.0f, 2.0);
    }

    static final class AnimEditBox
    extends EditBox {
        private long born = System.currentTimeMillis();
        private int delay = 0;

        AnimEditBox(Font font, int x, int y, int w, int h, Component msg) {
            super(font, x, y, w, h, msg);
        }

        AnimEditBox delayed(int ms) {
            this.delay = ms;
            return this;
        }

        AnimEditBox noIntro() {
            this.born = 0L;
            return this;
        }

        public void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float d) {
            float p = Ui.easeOut((float)(System.currentTimeMillis() - this.born - (long)this.delay) / 220.0f);
            if (p < 0.02f || globalAlpha < 0.3f) {
                return;
            }
            g.pose().pushMatrix();
            g.pose().translate(0.0f, (1.0f - p) * 7.0f);
            super.extractWidgetRenderState(g, mx, my, d);
            g.pose().popMatrix();
        }
    }

    static final class Swatch
    extends Base {
        private final Supplier<String> get;
        private final Consumer<String> set;

        Swatch(int x, int y, Supplier<String> get, Consumer<String> set) {
            super(x, y, 20, 20);
            this.get = get;
            this.set = set;
        }

        @Override
        protected void draw(GuiGraphicsExtractor g, int mx, int my) {
            this.hover(this.over(mx, my));
            String v = this.get.get();
            boolean ok = DonutPayConfig.validHex(v);
            int border = !ok ? 0xFF3030 : Gfx.lerp(0x9090A0, 0xFFFFFF, this.hv) & 0xFFFFFF;
            int grow = (int)(this.hv * 1.5f);
            g.fill(this.getX() - grow, this.getY() - grow, this.getX() + 20 + grow, this.getY() + 20 + grow, this.c(1.0f, border));
            g.fill(this.getX() + 1 - grow, this.getY() + 1 - grow, this.getX() + 19 + grow, this.getY() + 19 + grow, this.c(1.0f, ok ? DonutPayConfig.rgb(v) : 0x222222));
        }

        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            String cur = this.get.get();
            int next = 0;
            for (int i = 0; i < PALETTE.length; ++i) {
                if (!PALETTE[i].equalsIgnoreCase(cur)) continue;
                next = (i + 1) % PALETTE.length;
                break;
            }
            this.set.accept(PALETTE[next]);
        }
    }

    static final class Cycle
    extends Base {
        private final String label;
        private final Supplier<String> value;
        private final Runnable next;
        private final Runnable prev;
        private final IntSupplier accent;
        private String lastValue = null;
        private long slideMs = 0L;
        private int slideDir = 1;

        Cycle(int x, int y, int w, String label, Supplier<String> value, Runnable next, Runnable prev, IntSupplier accent) {
            super(x, y, w, 20);
            this.label = label;
            this.value = value;
            this.next = next;
            this.prev = prev;
            this.accent = accent;
        }

        @Override
        protected void draw(GuiGraphicsExtractor g, int mx, int my) {
            this.hover(this.over(mx, my));
            this.card(g);
            Font f = Cycle.font();
            int col = this.accent.getAsInt();
            String v = this.value.get();
            if (this.lastValue != null && !this.lastValue.equals(v)) {
                this.slideMs = System.currentTimeMillis();
            }
            this.lastValue = v;
            float k = Ui.easeOut((float)(System.currentTimeMillis() - this.slideMs) / 200.0f);
            int off = (int)((1.0f - k) * 9.0f * (float)this.slideDir);
            this.text(g, "<", this.getX() + 6 - (int)(this.hv * 2.0f), this.getY() + 6, col);
            this.text(g, ">", this.getX() + this.getWidth() - 11 + (int)(this.hv * 2.0f), this.getY() + 6, col);
            Object s = this.label + ": " + v;
            int maxW = this.getWidth() - 28;
            while (((String)s).length() > 4 && f.width((String)s) > maxW) {
                s = ((String)s).substring(0, ((String)s).length() - 1);
            }
            Gfx.text(g, f, (String)s, this.getX() + (this.getWidth() - f.width((String)s)) / 2 + off, this.getY() + 6, 1.0f, 0xFFFFFF, this.p * globalAlpha * (0.4f + 0.6f * k), true);
        }

        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            if (event.x() < (double)this.getX() + (double)this.getWidth() / 4.0) {
                this.slideDir = -1;
                this.prev.run();
            } else {
                this.slideDir = 1;
                this.next.run();
            }
        }
    }

    static final class Stepper
    extends Base {
        private final String label;
        private final String fmt;
        private final DoubleSupplier get;
        private final DoubleConsumer set;
        private final double step;
        private final double min;
        private final double max;
        private double last = Double.NaN;
        private long flashMs = 0L;

        Stepper(int x, int y, int w, String label, DoubleSupplier get, DoubleConsumer set, double step, double min, double max, String fmt) {
            super(x, y, w, 20);
            this.label = label;
            this.get = get;
            this.set = set;
            this.step = step;
            this.min = min;
            this.max = max;
            this.fmt = fmt;
        }

        @Override
        protected void draw(GuiGraphicsExtractor g, int mx, int my) {
            this.hover(this.over(mx, my));
            this.card(g);
            Font f = Stepper.font();
            this.text(g, this.label, this.getX() + 6, this.getY() + 6, 0xFFFFFF);
            double v0 = this.get.getAsDouble();
            if (!Double.isNaN(this.last) && v0 != this.last) {
                this.flashMs = System.currentTimeMillis();
            }
            this.last = v0;
            float flash = Mth.clamp((float)(1.0f - (float)(System.currentTimeMillis() - this.flashMs) / 250.0f), (float)0.0f, (float)1.0f);
            int sx = this.getX() + this.getWidth() - 76;
            g.fill(sx, this.getY() + 3, sx + 14, this.getY() + 17, this.c(0.25f, 0xFFFFFF));
            g.fill(sx + 62, this.getY() + 3, sx + 76, this.getY() + 17, this.c(0.25f, 0xFFFFFF));
            this.text(g, "-", sx + 5, this.getY() + 6, 0xFFFFFF);
            this.text(g, "+", sx + 67, this.getY() + 6, 0xFFFFFF);
            String v = String.format(Locale.ROOT, this.fmt, v0);
            float sc = 1.0f + 0.25f * flash;
            int vx = sx + 14 + (int)((48.0f - (float)f.width(v) * sc) / 2.0f);
            Gfx.text(g, f, v, vx, this.getY() + 6 - (int)(flash * 2.0f), sc, Gfx.lerp(16767078, 0xFFFFFF, flash) & 0xFFFFFF, this.p * globalAlpha, true);
        }

        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            int sx = this.getX() + this.getWidth() - 76;
            double mx = event.x();
            if (mx < (double)sx) {
                return;
            }
            double dir = mx < (double)(sx + 38) ? -this.step : this.step;
            double v = (double)Math.round((this.get.getAsDouble() + dir) / this.step) * this.step;
            this.set.accept(Math.max(this.min, Math.min(this.max, v)));
        }
    }

    static final class Toggle
    extends Base {
        private final String label;
        private final BooleanSupplier get;
        private final Consumer<Boolean> set;
        private final IntSupplier accent;
        private float knob = -1.0f;

        Toggle(int x, int y, int w, String label, BooleanSupplier get, Consumer<Boolean> set, IntSupplier accent) {
            super(x, y, w, 20);
            this.label = label;
            this.get = get;
            this.set = set;
            this.accent = accent;
        }

        @Override
        protected void draw(GuiGraphicsExtractor g, int mx, int my) {
            this.hover(this.over(mx, my));
            this.card(g);
            this.text(g, this.label, this.getX() + 6, this.getY() + 6, 0xFFFFFF);
            boolean on = this.get.getAsBoolean();
            if (this.knob < 0.0f) {
                this.knob = on ? 1.0f : 0.0f;
            }
            this.knob += ((on ? 1.0f : 0.0f) - this.knob) * 0.35f;
            int px = this.getX() + this.getWidth() - 30;
            int py = this.getY() + 4;
            Gfx.rounded(g, px, py, 24, 12, this.c(1.0f, Gfx.lerp(3816008, this.accent.getAsInt(), this.knob) & 0xFFFFFF));
            int kx = px + 1 + (int)(12.0f * this.knob);
            g.fill(kx, py + 1, kx + 10, py + 11, this.c(1.0f, 0xFFFFFF));
        }

        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            this.set.accept(!this.get.getAsBoolean());
        }
    }

    static final class Btn
    extends Base {
        private final Supplier<String> label;
        private final IntSupplier rgb;
        private final Runnable action;
        private BooleanSupplier enabled = () -> true;
        private BooleanSupplier selected = () -> false;
        private long pulseMs = 0L;

        Btn(int x, int y, int w, int h, Supplier<String> label, IntSupplier rgb, Runnable action) {
            super(x, y, w, h);
            this.label = label;
            this.rgb = rgb;
            this.action = action;
        }

        Btn enabledWhen(BooleanSupplier e) {
            this.enabled = e;
            return this;
        }

        Btn selectedWhen(BooleanSupplier s) {
            this.selected = s;
            return this;
        }

        @Override
        protected void draw(GuiGraphicsExtractor g, int mx, int my) {
            int col = this.rgb.getAsInt();
            boolean en = this.enabled.getAsBoolean();
            boolean sel = this.selected.getAsBoolean();
            this.hover(en && this.over(mx, my));
            float pulse = Mth.clamp((float)(1.0f - (float)(System.currentTimeMillis() - this.pulseMs) / 180.0f), (float)0.0f, (float)1.0f);
            float a = !en ? 0.12f : (sel ? 0.5f : 0.22f + 0.22f * this.hv);
            Gfx.rounded(g, this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.c(a + 0.3f * pulse, en ? col : 0x777777));
            float edge = Math.max(sel ? 0.9f : 0.0f, this.hv);
            if (edge > 0.05f) {
                Gfx.outline(g, this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.c(0.85f * edge, col));
            }
            String s = this.label.get();
            Font f = Btn.font();
            this.text(g, s, this.getX() + (this.getWidth() - f.width(s)) / 2, this.getY() + (this.getHeight() - 8) / 2 - (int)(this.hv * 0.9f), en ? 0xFFFFFF : 0x888888);
        }

        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            if (!this.enabled.getAsBoolean()) {
                return;
            }
            this.pulseMs = System.currentTimeMillis();
            this.action.run();
        }
    }

    static final class Label
    extends Base {
        private final String text;

        Label(int x, int y, int w, int h, String text) {
            super(x, y, w, h);
            this.text = text;
            this.active = false;
        }

        @Override
        protected void draw(GuiGraphicsExtractor g, int mx, int my) {
            this.card(g);
            this.text(g, this.text, this.getX() + 6, this.getY() + (this.getHeight() - 8) / 2, 0xFFFFFF);
        }
    }

    static final class Panel
    extends Base {
        private final Painter painter;

        Panel(int x, int y, int w, int h, Painter painter) {
            super(x, y, w, h);
            this.painter = painter;
            this.active = false;
        }

        @Override
        protected boolean animated() {
            return false;
        }

        @Override
        protected void draw(GuiGraphicsExtractor g, int mx, int my) {
            this.painter.paint(g, mx, my);
        }
    }

    static final class End
    extends Base {
        End() {
            super(0, 0, 1, 1);
            this.active = false;
        }

        @Override
        protected boolean animated() {
            return false;
        }

        @Override
        protected void draw(GuiGraphicsExtractor g, int mx, int my) {
            g.pose().popMatrix();
            globalAlpha = 1.0f;
        }
    }

    static final class Begin
    extends Base {
        private final Anim anim;
        private final int cx;
        private final int cy;
        private final int sw;
        private final int sh;
        private final DoubleSupplier dim;

        Begin(int sw, int sh, Anim anim, int cx, int cy, DoubleSupplier dim) {
            super(0, 0, sw, sh);
            this.anim = anim;
            this.cx = cx;
            this.cy = cy;
            this.sw = sw;
            this.sh = sh;
            this.dim = dim;
            this.active = false;
        }

        @Override
        protected boolean animated() {
            return false;
        }

        @Override
        protected void draw(GuiGraphicsExtractor g, int mx, int my) {
            this.anim.checkFinished();
            globalAlpha = this.anim.alpha();
            g.fill(0, 0, this.sw, this.sh, Gfx.argb((float)this.dim.getAsDouble() * globalAlpha, 0));
            float s = this.anim.scale();
            g.pose().pushMatrix();
            g.pose().translate(0.0f, this.anim.dy());
            g.pose().translate((float)this.cx, (float)this.cy);
            g.pose().scale(s, s);
            g.pose().translate((float)(-this.cx), (float)(-this.cy));
        }
    }

    static abstract class Base
    extends AbstractWidget {
        long born = System.currentTimeMillis();
        int delay = 0;
        float p = 1.0f;
        float hv = 0.0f;

        Base(int x, int y, int w, int h) {
            super(x, y, w, h, (Component)Component.empty());
        }

        Base delayed(int ms) {
            this.delay = ms;
            return this;
        }

        Base noIntro() {
            this.born = 0L;
            return this;
        }

        protected boolean animated() {
            return true;
        }

        protected void updateWidgetNarration(NarrationElementOutput out) {
        }

        protected final void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float d) {
            if (!this.animated()) {
                this.draw(g, mx, my);
                return;
            }
            this.p = Ui.easeOut((float)(System.currentTimeMillis() - this.born - (long)this.delay) / 220.0f);
            if (this.p < 0.02f) {
                return;
            }
            g.pose().pushMatrix();
            g.pose().translate(0.0f, (1.0f - this.p) * 7.0f);
            this.draw(g, mx, my);
            g.pose().popMatrix();
        }

        protected abstract void draw(GuiGraphicsExtractor var1, int var2, int var3);

        protected boolean over(int mx, int my) {
            return mx >= this.getX() && mx < this.getX() + this.getWidth() && my >= this.getY() && my < this.getY() + this.getHeight();
        }

        protected void hover(boolean on) {
            this.hv += ((on ? 1.0f : 0.0f) - this.hv) * 0.3f;
        }

        protected static Font font() {
            return Minecraft.getInstance().font;
        }

        protected int c(float alpha, int rgb) {
            return Gfx.argb(alpha * this.p * globalAlpha, rgb);
        }

        protected void text(GuiGraphicsExtractor g, String s, int x, int y, int rgb) {
            float a = this.p * globalAlpha;
            if (a < 0.05f) {
                return;
            }
            g.text(Base.font(), s, x, y, Gfx.argb(a, rgb), true);
        }

        protected void card(GuiGraphicsExtractor g) {
            DonutPayConfig cfg = DonutPayConfig.get();
            float k = (float)Mth.clamp((int)cfg.uiCardOpacity, (int)0, (int)200) / 100.0f;
            Gfx.rounded(g, this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.c((0.09f + 0.09f * this.hv) * k, 0xFFFFFF));
            if (this.hv > 0.05f) {
                int r;
                int sx;
                int l;
                int acc = DonutPayConfig.rgb(cfg.uiAccent);
                if (cfg.uiHoverGlow) {
                    Gfx.outline(g, this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.c(0.6f * this.hv, acc));
                }
                if (cfg.uiShine && (l = Math.max(sx = this.getX() + (int)((float)(System.currentTimeMillis() % 700L) / 700.0f * (float)(this.getWidth() + 12)) - 6, this.getX() + 1)) < (r = Math.min(sx + 5, this.getX() + this.getWidth() - 1))) {
                    g.fill(l, this.getY() + 1, r, this.getY() + this.getHeight() - 1, this.c(0.12f * this.hv, 0xFFFFFF));
                }
            }
        }
    }

    static final class Anim {
        final long opened = System.currentTimeMillis();
        private long closeStart = 0L;
        private Runnable onFinish;
        boolean fired = false;
        private final boolean fancy;

        Anim() {
            this(false);
        }

        Anim(boolean fancy) {
            this.fancy = fancy;
        }

        boolean closing() {
            return this.closeStart != 0L;
        }

        void startClose(Runnable finish) {
            if (this.closing()) {
                return;
            }
            this.closeStart = System.currentTimeMillis();
            this.onFinish = finish;
        }

        private float speed() {
            return this.fancy ? (float)Mth.clamp((int)DonutPayConfig.get().uiSpeed, (int)40, (int)300) / 100.0f : 1.0f;
        }

        private float t() {
            return (float)(System.currentTimeMillis() - this.opened) * this.speed();
        }

        float closeK() {
            return this.closing() ? Mth.clamp((float)((float)(System.currentTimeMillis() - this.closeStart) * this.speed() / 150.0f), (float)0.0f, (float)1.0f) : 0.0f;
        }

        private String mode() {
            return this.fancy ? String.valueOf(DonutPayConfig.get().uiIntro) : "pop";
        }

        float scale() {
            float open = Ui.easeOutBack(this.t() / 260.0f);
            float base = switch (this.mode()) {
                case "zoom" -> 0.55f + 0.45f * open;
                case "fade", "slide", "drop" -> 1.0f;
                default -> 0.88f + 0.12f * open;
            };
            return base * (1.0f - 0.07f * this.closeK());
        }

        float dy() {
            return switch (this.mode()) {
                case "slide" -> -(1.0f - Ui.easeOut(this.t() / 380.0f)) * 50.0f;
                case "drop" -> -(1.0f - Ui.easeOutBack(this.t() / 520.0f)) * 90.0f;
                default -> 0.0f;
            };
        }

        float alpha() {
            float a = Mth.clamp((float)(this.t() / 170.0f), (float)0.0f, (float)1.0f);
            return a * (1.0f - this.closeK());
        }

        void checkFinished() {
            if (this.closing() && this.closeK() >= 1.0f && !this.fired) {
                this.fired = true;
                Ui.later(this.onFinish);
            }
        }
    }

    static interface Painter {
        public void paint(GuiGraphicsExtractor var1, int var2, int var3);
    }
}


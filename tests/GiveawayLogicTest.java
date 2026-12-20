package com.donutpay;
import java.lang.reflect.*;
public class T {
  static int fail=0; static void eq(Object a,Object b,String n){ boolean ok=java.util.Objects.equals(a,b); if(!ok)fail++; System.out.println((ok?"PASS ":"FAIL ")+n+(ok?"":"  got="+a+" want="+b)); }
  static void chat(String login,String text){ Giveaway.onChat(new TwitchChat.Msg(login,login,text,0xFFFFFF,0)); }
  public static void main(String[] x) throws Exception {
    eq(TwitchChat.parseChannel("https://www.twitch.tv/NeeIsNeeDonut"),"neeisneedonut","full link");
    eq(TwitchChat.parseChannel("twitch.tv/neeisneedonut/"),"neeisneedonut","no scheme, trailing slash");
    eq(TwitchChat.parseChannel("https://www.twitch.tv/popout/somebody/chat?popout="),"somebody","popout link");
    eq(TwitchChat.parseChannel("@SomeBody"),"somebody","at-name");
    eq(TwitchChat.parseChannel("https://youtube.com/@nee"),null,"youtube rejected");
    eq(TwitchChat.parseChannel("ab"),null,"too short");
    // parse a real-looking IRC line through the private handler
    Method h=TwitchChat.class.getDeclaredMethod("handle",String.class,Class.forName("com.donutpay.TwitchChat$Listener"),java.net.http.WebSocket.class,String.class); h.setAccessible(true);
    Giveaway.start();
    h.invoke(null,"@badge-info=;color=#1E90FF;display-name=Cool\\sViewer;id=1 :coolviewer!coolviewer@coolviewer.tmi.twitch.tv PRIVMSG #nee :!join Steve_99",null,null,"nee");
    eq(Giveaway.ENTRIES.get("coolviewer"),"Steve_99","IRC line -> entry");
    eq(TwitchChat.recent(5).get(0).display(),"Cool Viewer","display-name unescape");
    eq(TwitchChat.recent(5).get(0).rgb(),0x1E90FF,"tag colour");
    chat("a","!join"); eq(Giveaway.ENTRIES.containsKey("a"),false,"bare !join ignored by default");
    chat("b","!joinnow Alex"); eq(Giveaway.ENTRIES.containsKey("b"),false,"!joinnow is not !join");
    chat("c","!JOIN Alex1"); eq(Giveaway.ENTRIES.get("c"),"Alex1","case-insensitive command");
    chat("d","!join alex1"); eq(Giveaway.ENTRIES.containsKey("d"),false,"duplicate MC name rejected");
    chat("c","!join Alex2"); eq(Giveaway.ENTRIES.get("c"),"Alex2","entrant may change name");
    chat("e","!join bad!name"); eq(Giveaway.ENTRIES.containsKey("e"),false,"invalid name rejected");
    chat("f","!join ab"); eq(Giveaway.ENTRIES.containsKey("f"),false,"name too short rejected");
    for(int i=0;i<20;i++) chat("u"+i,"!join Player"+i);
    eq(Giveaway.ENTRIES.size(),22,"entry count");
    Giveaway.closeJoins(); chat("late","!join Late1"); eq(Giveaway.ENTRIES.containsKey("late"),false,"no joins after close");
    DonutPayConfig.get().giveawayWinners=3;
    eq(Giveaway.drawRandom(),true,"draw ok"); eq(Giveaway.WINNERS.size(),3,"3 distinct winners"); eq(new java.util.HashSet<>(Giveaway.WINNERS).size(),3,"no duplicate winners");
    java.util.List<String> first=new java.util.ArrayList<>(Giveaway.WINNERS); Giveaway.reroll();
    boolean overlap=false; for(String w:Giveaway.WINNERS) if(first.contains(w)) overlap=true; eq(overlap,false,"reroll excludes prior winners");
    Giveaway.setWinner("Steve_99"); eq(Giveaway.WINNERS.get(0),"Steve_99","manual winner");
    eq(Giveaway.setWinner("no spaces"),false,"manual winner validated");
    // fairness smoke test: 10k single draws over 5 entrants
    DonutPayConfig.get().giveawayWinners=1; int[] cnt=new int[5];
    for(int i=0;i<10000;i++){ Giveaway.end(); Giveaway.start(); for(int k=0;k<5;k++) chat("v"+k,"!join Pl"+k); Giveaway.drawRandom(); cnt[Integer.parseInt(Giveaway.WINNERS.get(0).substring(2))]++; }
    boolean fair=true; for(int c:cnt) if(c<1800||c>2200) fair=false; eq(fair,true,"draw roughly uniform "+java.util.Arrays.toString(cnt));
    eq(GameList.columns().get(0).size()+"/"+GameList.columns().get(1).size()+"/"+GameList.columns().get(2).size(),"11/10/10","game columns 11/10/10");
    eq(GameList.columns().get(0).get(0)+"|"+GameList.columns().get(2).get(9),"Raffle|NeeIsNee's Casino","order preserved");
    eq(GameList.addExtra("Tag"),true,"extra game added"); eq(GameList.all(GameList.columns()).size(),32,"32 games"); eq(GameList.addExtra("Tag"),false,"duplicate extra rejected");
    eq(Giveaway.fmtTime(150000),"2:30","fmtTime");
    System.out.println(fail==0?"ALL PASS":"FAILURES: "+fail); System.exit(fail);
  }
}

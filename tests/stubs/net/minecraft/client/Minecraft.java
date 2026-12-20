package net.minecraft.client;
public class Minecraft {
    public static class Kb { public String clip = ""; public void setClipboard(String s) { clip = s; } }
    public final Kb keyboardHandler = new Kb();
    private static final Minecraft I = new Minecraft();
    public static Minecraft getInstance() { return I; }
    public void execute(Runnable r) { r.run(); }
}

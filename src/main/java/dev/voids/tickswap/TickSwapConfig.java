package dev.voids.tickswap;

import net.minecraft.client.MinecraftClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class TickSwapConfig {
    public static boolean enabled = true;
    public static boolean safeMode = true;
    public static boolean autoDetect = true;
    public static boolean showMessages = true;
    public static int delayTicks = 2;
    public static int returnDelayTicks = 2;
    private static Path file() { return MinecraftClient.getInstance().runDirectory.toPath().resolve("config/tickswap.properties"); }
    public static void load() {
        Properties p = new Properties();
        try { Path f=file(); if (Files.exists(f)) try (var in=Files.newInputStream(f)) { p.load(in); } }
        catch (IOException ignored) {}
        enabled=Boolean.parseBoolean(p.getProperty("enabled","true"));
        safeMode=Boolean.parseBoolean(p.getProperty("safeMode","true"));
        autoDetect=Boolean.parseBoolean(p.getProperty("autoDetect","true"));
        showMessages=Boolean.parseBoolean(p.getProperty("showMessages","true"));
        delayTicks=clamp(p.getProperty("delayTicks","2"),1,10);
        returnDelayTicks=clamp(p.getProperty("returnDelayTicks","2"),1,10);
    }
    public static void save() {
        Properties p=new Properties(); p.setProperty("enabled",Boolean.toString(enabled)); p.setProperty("safeMode",Boolean.toString(safeMode)); p.setProperty("autoDetect",Boolean.toString(autoDetect)); p.setProperty("showMessages",Boolean.toString(showMessages)); p.setProperty("delayTicks",Integer.toString(delayTicks)); p.setProperty("returnDelayTicks",Integer.toString(returnDelayTicks));
        try { Path f=file(); Files.createDirectories(f.getParent()); try (var out=Files.newOutputStream(f)) { p.store(out,"TickSwap settings"); } } catch(IOException ignored) {}
    }
    private static int clamp(String s,int min,int max) { try { return Math.max(min,Math.min(max,Integer.parseInt(s))); } catch(Exception e) { return 2; } }
    private TickSwapConfig() {}
}
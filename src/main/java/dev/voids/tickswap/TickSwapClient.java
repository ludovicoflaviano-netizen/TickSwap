package dev.voids.tickswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;
import java.util.Queue;

public final class TickSwapClient implements ClientModInitializer {
    private static final Queue<Step> QUEUE = new ArrayDeque<>();
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("tickswap", "main"));
    private static int ticksUntilNext;
    private static int restoreSlot;
    private static KeyBinding stunSlam,lunge,density,breach,shieldStun,openSettings;
    private record Step(int slot,int waitAfter) {}

    @Override public void onInitializeClient() {
        TickSwapConfig.load();
        stunSlam=bind("key.tickswap.stun_slam",GLFW.GLFW_KEY_G);
        lunge=bind("key.tickswap.lunge_swap",GLFW.GLFW_KEY_H);
        density=bind("key.tickswap.density_swap",GLFW.GLFW_KEY_J);
        breach=bind("key.tickswap.breach_swap",GLFW.GLFW_KEY_K);
        shieldStun=bind("key.tickswap.shield_stun",GLFW.GLFW_KEY_L);
        openSettings=bind("key.tickswap.settings",GLFW.GLFW_KEY_O);
        ClientTickEvents.END_CLIENT_TICK.register(TickSwapClient::tick);
    }
    private static KeyBinding bind(String name,int key) { return KeyBindingHelper.registerKeyBinding(new KeyBinding(name,InputUtil.Type.KEYSYM,key,CATEGORY)); }
    private static void tick(MinecraftClient c) {
        if(openSettings.wasPressed() && c.player!=null) { c.setScreen(new TickSwapSettingsScreen(c.currentScreen)); return; }
        if(c.player==null||c.world==null||c.currentScreen!=null) return;
        if(!TickSwapConfig.enabled) return;
        if(stunSlam.wasPressed()) run(c,"Stun slam",Kind.AXE,Kind.MACE,true);
        if(lunge.wasPressed()) run(c,"Lunge swap",Kind.SPEAR,Kind.MACE,true);
        if(density.wasPressed()) run(c,"Density swap",Kind.MACE,Kind.AXE,true);
        if(breach.wasPressed()) run(c,"Breach swap",Kind.MACE,Kind.AXE,true);
        if(shieldStun.wasPressed()) run(c,"Shield stun",Kind.AXE,Kind.RESTORE,true);
        if(!QUEUE.isEmpty()) {
            if(ticksUntilNext>0) ticksUntilNext--;
            else { Step s=QUEUE.poll(); if(s!=null) { c.player.getInventory().setSelectedSlot(s.slot()); ticksUntilNext=s.waitAfter(); } }
        }
    }
    private enum Kind { AXE,MACE,SPEAR,RESTORE }
    private static int find(MinecraftClient c,Kind kind) {
        if(kind==Kind.RESTORE) return restoreSlot;
        for(int i=0;i<9;i++) { ItemStack stack=c.player.getInventory().getStack(i); String id=Registries.ITEM.getId(stack.getItem()).getPath();
            boolean match=switch(kind) { case AXE -> id.endsWith("_axe"); case MACE -> id.equals("mace"); case SPEAR -> id.equals("spear")||id.endsWith("_spear"); default -> false; };
            if(match) return i;
        }
        return -1;
    }
    private static void run(MinecraftClient c,String label,Kind first,Kind second,boolean restore) {
        if(!QUEUE.isEmpty()) { if(TickSwapConfig.safeMode) notify(c,"Safe mode: sequence already running"); return; }
        int a=find(c,first), b=second==Kind.RESTORE?c.player.getInventory().getSelectedSlot():find(c,second);
        restoreSlot=c.player.getInventory().getSelectedSlot();
        if(TickSwapConfig.autoDetect && a<0) { notify(c,"No matching item found in hotbar"); return; }
        if(TickSwapConfig.autoDetect && b<0) { notify(c,"Second item not found in hotbar"); return; }
        if(!TickSwapConfig.autoDetect) { notify(c,"Enable auto-detect to use item-aware sequences"); return; }
        if(a==b) { notify(c,"Detected items occupy the same slot"); return; }
        QUEUE.add(new Step(a,TickSwapConfig.delayTicks));
        QUEUE.add(new Step(b,restore?TickSwapConfig.returnDelayTicks:0));
        if(restore && second!=Kind.RESTORE) QUEUE.add(new Step(restoreSlot,0));
        ticksUntilNext=0;
        notify(c,label+" queued · "+TickSwapConfig.delayTicks+" tick delay");
    }
    private static void notify(MinecraftClient c,String message) { if(TickSwapConfig.showMessages&&c.player!=null) c.player.sendMessage(Text.literal("[TickSwap] "+message),true); }
}
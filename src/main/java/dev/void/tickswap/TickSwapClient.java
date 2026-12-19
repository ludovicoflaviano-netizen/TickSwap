package dev.void.tickswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Queue;

/** Client-only helper: schedules ordinary hotbar selection changes; never attacks or sends packets. */
public final class TickSwapClient implements ClientModInitializer {
    private static final Queue<Step> QUEUE = new ArrayDeque<>();
    private static int ticksUntilNext;
    private static boolean safeMode = true;
    private static int delayTicks = 2;
    private static int firstSlot = 0;  // UI/configurable hotbar slots, zero-based
    private static int secondSlot = 1;
    private static KeyBinding stunSlam, lunge, density, breach, shieldStun, safeToggle;

    private record Step(int slot, int waitAfter) {}

    @Override public void onInitializeClient() {
        stunSlam = bind("key.tickswap.stun_slam", GLFW.GLFW_KEY_G);
        lunge = bind("key.tickswap.lunge_swap", GLFW.GLFW_KEY_H);
        density = bind("key.tickswap.density_swap", GLFW.GLFW_KEY_J);
        breach = bind("key.tickswap.breach_swap", GLFW.GLFW_KEY_K);
        shieldStun = bind("key.tickswap.shield_stun", GLFW.GLFW_KEY_L);
        safeToggle = bind("key.tickswap.safe_mode", GLFW.GLFW_KEY_O);
        ClientTickEvents.END_CLIENT_TICK.register(TickSwapClient::tick);
    }

    private static KeyBinding bind(String translationKey, int key) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(translationKey, InputUtil.Type.KEYSYM, key, "category.tickswap"));
    }

    private static void tick(MinecraftClient client) {
        if (safeToggle.wasPressed()) {
            safeMode = !safeMode;
            if (client.player != null) client.player.sendMessage(net.minecraft.text.Text.literal("TickSwap safe mode: " + (safeMode ? "ON" : "OFF")), true);
        }
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        if (stunSlam.wasPressed()) schedule(client, firstSlot, secondSlot);
        if (lunge.wasPressed()) schedule(client, secondSlot, firstSlot);
        if (density.wasPressed()) schedule(client, firstSlot, secondSlot);
        if (breach.wasPressed()) schedule(client, secondSlot, firstSlot);
        if (shieldStun.wasPressed()) schedule(client, secondSlot, firstSlot); // switch to axe manually attack, then return

        if (!QUEUE.isEmpty()) {
            if (ticksUntilNext > 0) ticksUntilNext--;
            else {
                Step step = QUEUE.poll();
                if (step != null) {
                    client.player.getInventory().selectedSlot = step.slot();
                    ticksUntilNext = step.waitAfter();
                }
            }
        }
    }

    private static void schedule(MinecraftClient client, int first, int second) {
        if (!QUEUE.isEmpty()) return; // safe mode never overlaps sequences
        if (safeMode && (first < 0 || first > 8 || second < 0 || second > 8 || first == second)) return;
        QUEUE.add(new Step(first, Math.max(1, delayTicks)));
        QUEUE.add(new Step(second, 0));
        ticksUntilNext = 0;
        client.player.sendMessage(net.minecraft.text.Text.literal("TickSwap queued (" + delayTicks + " tick delay)"), true);
    }
}

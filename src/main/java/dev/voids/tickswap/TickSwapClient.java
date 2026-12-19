package dev.voids.tickswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;

public final class TickSwapClient implements ClientModInitializer {
    private enum Weapon { AXE, MACE, SPEAR }

    private static boolean attackWasDown;
    private static int stage;
    private static int waitTicks;
    private static int cooldownTicks;
    private static int originalSlot = -1;
    private static int targetSlot = -1;
    private static String activeLabel = "";

    @Override
    public void onInitializeClient() {
        TickSwapConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(TickSwapClient::tick);
    }

    private static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.currentScreen != null) {
            attackWasDown = false;
            return;
        }

        boolean attackDown = client.options.attackKey.isPressed();
        boolean newAttack = attackDown && !attackWasDown;
        attackWasDown = attackDown;

        if (cooldownTicks > 0) cooldownTicks--;

        if (stage == 1) {
            if (waitTicks > 0) {
                waitTicks--;
            } else {
                client.player.getInventory().setSelectedSlot(targetSlot);
                stage = 2;
                waitTicks = TickSwapConfig.returnDelayTicks;
                notify(client, activeLabel + " · switched");
            }
        } else if (stage == 2) {
            if (waitTicks > 0) {
                waitTicks--;
            } else {
                if (originalSlot >= 0 && originalSlot < 9) {
                    client.player.getInventory().setSelectedSlot(originalSlot);
                }
                stage = 0;
                cooldownTicks = 4;
                notify(client, activeLabel + " · restored");
                originalSlot = -1;
                targetSlot = -1;
                activeLabel = "";
            }
        }

        if (!TickSwapConfig.enabled || !newAttack || stage != 0 || cooldownTicks > 0) return;
        if (!(client.crosshairTarget instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity)) return;

        int heldSlot = client.player.getInventory().getSelectedSlot();
        ItemStack held = client.player.getInventory().getStack(heldSlot);
        Weapon heldWeapon = weaponOf(held);
        if (heldWeapon == null) return;

        Weapon targetWeapon = switch (heldWeapon) {
            case AXE -> Weapon.MACE;
            case MACE -> Weapon.AXE;
            case SPEAR -> Weapon.MACE;
        };

        int foundSlot = find(client, targetWeapon);
        if (foundSlot < 0 || foundSlot == heldSlot) return;
        if (TickSwapConfig.safeMode && stage != 0) return;

        originalSlot = heldSlot;
        targetSlot = foundSlot;
        activeLabel = heldWeapon.name() + " → " + targetWeapon.name();
        stage = 1;
        waitTicks = TickSwapConfig.delayTicks;
        notify(client, activeLabel + " · queued");
    }

    private static Weapon weaponOf(ItemStack stack) {
        if (stack.isEmpty()) return null;
        String id = Registries.ITEM.getId(stack.getItem()).getPath();
        if (id.equals("mace")) return Weapon.MACE;
        if (id.equals("spear") || id.endsWith("_spear")) return Weapon.SPEAR;
        if (id.endsWith("_axe")) return Weapon.AXE;
        return null;
    }

    private static int find(MinecraftClient client, Weapon wanted) {
        for (int slot = 0; slot < 9; slot++) {
            if (weaponOf(client.player.getInventory().getStack(slot)) == wanted) return slot;
        }
        return -1;
    }

    private static void notify(MinecraftClient client, String message) {
        if (TickSwapConfig.showMessages && client.player != null) {
            client.player.sendMessage(Text.literal("[TickSwap] " + message), true);
        }
    }
}

package pl.cheaty;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

/**
 * Snapshots the player's armor, main inventory and hotbar while nothing is shuffled,
 * so a bind press after getting hit by a "kostka"-style item can click everything back
 * into its remembered slot. Slots 5-44 are armor (5-8) + main inventory (9-35) + hotbar
 * (36-44) in PlayerScreenHandler; slot 45 is the offhand.
 */
public final class AntyKostka {
    private static final int FIRST_SLOT = 5, LAST_SLOT = 45;
    private static final Map<Integer, ItemStack> snapshot = new HashMap<>();

    private AntyKostka() {}

    public static void tick(MinecraftClient client) {
        if (!Cheaty.config.antyKostka || client.player == null || client.currentScreen != null) return;
        var handler = client.player.playerScreenHandler;
        for (int slot = FIRST_SLOT; slot <= LAST_SLOT; slot++) {
            snapshot.put(slot, handler.getSlot(slot).getStack().copy());
        }
    }

    public static void restore(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null || snapshot.isEmpty()) return;
        var handler = client.player.playerScreenHandler;
        int syncId = handler.syncId;
        var slots = new TreeSet<>(snapshot.keySet());

        for (int target : slots) {
            ItemStack want = snapshot.get(target);
            if (matches(handler.getSlot(target).getStack(), want)) continue;

            Integer source = null;
            for (int cand : slots) {
                if (cand == target) continue;
                ItemStack current = handler.getSlot(cand).getStack();
                if (matches(current, want) && !matches(current, snapshot.get(cand))) {
                    source = cand;
                    break;
                }
            }
            if (source == null) continue; // item isn't in the inventory anymore (used, dropped, etc.)

            // Three-click cursor dance: pick up target's item, swap it for source's item, drop the rest back.
            client.interactionManager.clickSlot(syncId, target, 0, SlotActionType.PICKUP, client.player);
            client.interactionManager.clickSlot(syncId, source, 0, SlotActionType.PICKUP, client.player);
            client.interactionManager.clickSlot(syncId, target, 0, SlotActionType.PICKUP, client.player);
        }
        if (client.player != null) {
            client.player.sendMessage(net.minecraft.text.Text.literal("Anty Kostka: przywrócono ekwipunek"), true);
        }
    }

    private static boolean matches(ItemStack a, ItemStack b) {
        if (a.isEmpty() || b.isEmpty()) return a.isEmpty() && b.isEmpty();
        return ItemStack.areItemsAndComponentsEqual(a, b) && a.getCount() == b.getCount();
    }
}

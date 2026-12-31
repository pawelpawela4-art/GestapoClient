package pl.cheaty;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashSet;
import java.util.Set;

public final class AntyWlotka {
    private static final Set<String> gliding = new HashSet<>();
    private static final java.util.Map<String, Long> notices = new java.util.HashMap<>();
    private static int tickCounter;

    private AntyWlotka() {}

    public static void tick(MinecraftClient client) {
        if (!Cheaty.config.antyWlotka || client.world == null || client.player == null) return;
        if (++tickCounter % 5 != 0) return;

        Set<String> nowGliding = new HashSet<>();
        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof PlayerEntity player) || player == client.player) continue;
            if (!player.isGliding() || client.player.distanceTo(player) > Cheaty.config.antyWlotkaRange) continue;

            String name = player.getName().getString();
            nowGliding.add(name);
            if (gliding.add(name)) {
                notices.put(name, System.currentTimeMillis() + 5000);
            }
        }
        gliding.retainAll(nowGliding);
    }

    public static void render(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden) return;

        long now = System.currentTimeMillis();
        notices.values().removeIf(expiry -> expiry < now);
        if (notices.isEmpty()) return;

        int y = 4;
        for (String name : notices.keySet()) {
            String line = "⚠ " + name + " leci na elytrze!";
            int w = client.textRenderer.getWidth(line) + 8;
            int x = client.getWindow().getScaledWidth() - w - 4;
            ctx.fill(x, y, x + w, y + 12, 0xB0000000);
            ctx.fill(x, y, x + 2, y + 12, 0xFFFF1E3C);
            ctx.drawTextWithShadow(client.textRenderer, line, x + 5, y + 2, 0xFFFFFFFF);
            y += 14;
        }
    }

    public static void registerHud() {
        HudRenderCallback.EVENT.register((ctx, tickDelta) -> render(ctx));
    }
}

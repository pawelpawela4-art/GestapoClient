package pl.cheaty;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class ArrayList {
    private ArrayList() {}

    public static void registerHud() {
        HudRenderCallback.EVENT.register((ctx, tickDelta) -> render(ctx));
    }

    private static void render(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Cheaty.config.arrayList || client.options.hudHidden) return;

        int y = 4;
        for (Module module : Module.values()) {
            if (!module.isOn()) continue;
            String text = module.label;
            int w = client.textRenderer.getWidth(text) + 6;
            int x = client.getWindow().getScaledWidth() - w - 4;
            ctx.fill(x, y, x + w, y + 10, 0x80000000);
            ctx.fill(x, y, x + 2, y + 10, 0xFFFF1E3C);
            ctx.drawTextWithShadow(client.textRenderer, text, x + 4, y + 1, 0xFFFFFFFF);
            y += 12;
        }
    }
}

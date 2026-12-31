package pl.cheaty;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class HitboxOverlay {
    // Index matches MenuScreen's color picker: 0 white, 1 red, 2 purple, 3 cyan, 4 green.
    private static final float[][] COLORS = {
            {1f, 1f, 1f}, {1f, 0.12f, 0.24f}, {0.66f, 0.33f, 0.97f}, {0.13f, 0.83f, 0.93f}, {0.29f, 0.87f, 0.5f}
    };

    private HitboxOverlay() {}

    public static void render(WorldRenderContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack matrices = ctx.matrixStack();
        if (!Cheaty.config.hitboxOverlay || client.world == null || client.player == null || matrices == null) return;

        Vec3d cam = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickDelta(false);
        VertexConsumerProvider.Immediate consumers = client.getBufferBuilders().getEntityVertexConsumers();
        var buffer = consumers.getBuffer(RenderLayer.getLines());
        float[] color = COLORS[Math.floorMod(Cheaty.config.hitboxColor, COLORS.length)];

        for (Entity e : client.world.getEntities()) {
            if (!Cheaty.isTarget(e) || client.player.distanceTo(e) > Cheaty.config.range) continue;

            // Real, unexpanded hitbox: shows what you actually have to hit, apart from Better Hitbox's margin.
            float w = e.getWidth() / 2f;
            Vec3d pos = e.getLerpedPos(delta).subtract(cam);
            Box box = new Box(pos.x - w, pos.y, pos.z - w, pos.x + w, pos.y + e.getHeight(), pos.z + w);

            matrices.push();
            VertexRendering.drawBox(matrices, buffer, box, color[0], color[1], color[2], 1f);
            matrices.pop();
        }
        consumers.draw();
    }
}

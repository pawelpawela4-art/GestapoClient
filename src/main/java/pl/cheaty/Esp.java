package pl.cheaty;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class Esp {
    private Esp() {}

    public static void render(WorldRenderContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack matrices = ctx.matrixStack();
        if (!Cheaty.config.esp || client.world == null || client.player == null || matrices == null) return;

        Camera camera = ctx.camera();
        Vec3d cam = camera.getPos();
        float delta = ctx.tickCounter().getTickDelta(false);
        VertexConsumerProvider.Immediate consumers = client.getBufferBuilders().getEntityVertexConsumers();
        var buffer = consumers.getBuffer(net.minecraft.client.render.RenderLayer.getLines());

        for (Entity e : client.world.getEntities()) {
            if (!Cheaty.isTarget(e) || client.player.distanceTo(e) > Cheaty.config.range) continue;

            float w = e.getWidth() / 2f + 0.05f;
            Vec3d pos = e.getLerpedPos(delta).subtract(cam);
            Box box = new Box(pos.x - w, pos.y, pos.z - w, pos.x + w, pos.y + e.getHeight() + 0.05, pos.z + w);
            float r = e instanceof PlayerEntity ? 1f : 0.25f;
            float g = e instanceof PlayerEntity ? 0.15f : 1f;
            float b = e instanceof PlayerEntity ? 0.25f : 0.5f;

            matrices.push();
            VertexRendering.drawBox(matrices, buffer, box, r, g, b, 1f);
            matrices.pop();
        }
        consumers.draw();
    }
}

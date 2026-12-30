package pl.cheaty;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public final class NameTags {
    private NameTags() {}

    public static void render(WorldRenderContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack matrices = ctx.matrixStack();
        if (!Cheaty.config.nameTags || client.world == null || client.player == null || matrices == null) return;

        Camera camera = ctx.camera();
        float delta = ctx.tickCounter().getTickDelta(false);
        VertexConsumerProvider.Immediate consumers = client.getBufferBuilders().getEntityVertexConsumers();

        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof LivingEntity living) || !Cheaty.isTarget(e)) continue;
            float distance = client.player.distanceTo(e);
            if (distance > Cheaty.config.range) continue;

            String label = e.getName().getString() + "  "
                    + String.format("%.1f❤", living.getHealth() + living.getAbsorptionAmount())
                    + "  " + Math.round(distance) + "m";
            Vec3d pos = e.getLerpedPos(delta).add(0, e.getHeight() + 0.9, 0).subtract(camera.getPos());
            float scale = 0.025f * Math.max(1f, distance / 8f);

            matrices.push();
            matrices.translate(pos.x, pos.y, pos.z);
            matrices.multiply(camera.getRotation());
            matrices.scale(scale, -scale, scale);
            client.textRenderer.draw(label, -client.textRenderer.getWidth(label) / 2f, 0f, 0xFFFFFFFF, false,
                    matrices.peek().getPositionMatrix(), consumers,
                    TextRenderer.TextLayerType.SEE_THROUGH, 0x90000000, 0xF000F0);
            matrices.pop();
        }
        consumers.draw();
    }
}

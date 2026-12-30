package pl.cheaty;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class Tracers {
    private Tracers() {}

    public static void render(WorldRenderContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Cheaty.config.tracers || client.world == null || client.player == null
                || ctx.matrixStack() == null) return;

        Camera camera = ctx.camera();
        Vec3d cam = camera.getPos();
        Vec3d start = Vec3d.fromPolar(camera.getPitch(), camera.getYaw());
        float delta = ctx.tickCounter().getTickDelta(false);
        Matrix4f m = ctx.matrixStack().peek().getPositionMatrix();
        BufferBuilder buf = Tessellator.getInstance()
                .begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        for (Entity e : client.world.getEntities()) {
            if (!Cheaty.isTarget(e) || client.player.distanceTo(e) > Cheaty.config.range) continue;
            Vec3d end = e.getLerpedPos(delta).add(0, e.getHeight() / 2.0, 0).subtract(cam);
            int color = e instanceof PlayerEntity ? 0xFFFF3B5C : 0xFF3BE8B0;
            buf.vertex(m, (float) start.x, (float) start.y, (float) start.z).color(color);
            buf.vertex(m, (float) end.x, (float) end.y, (float) end.z).color(color);
        }

        BuiltBuffer built = buf.endNullable();
        if (built == null) return;
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        BufferRenderer.drawWithGlobalProgram(built);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }
}

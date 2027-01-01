package pl.cheaty;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Set;

public final class BlockEsp {
    // The fixed set of blocks BlockESP looks for; a pickable target list can replace this later.
    private static final Set<Block> TARGETS = Set.of(
            Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
            Blocks.ANCIENT_DEBRIS, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE);
    private static final int RADIUS = 24;

    private BlockEsp() {}

    public static void render(WorldRenderContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack matrices = ctx.matrixStack();
        if (!Cheaty.config.blockEsp || client.world == null || client.player == null || matrices == null) return;

        Vec3d cam = ctx.camera().getPos();
        VertexConsumerProvider.Immediate consumers = client.getBufferBuilders().getEntityVertexConsumers();
        var buffer = consumers.getBuffer(RenderLayer.getLines());
        BlockPos center = client.player.getBlockPos();

        for (BlockPos pos : BlockPos.iterate(center.add(-RADIUS, -RADIUS, -RADIUS), center.add(RADIUS, RADIUS, RADIUS))) {
            if (!TARGETS.contains(client.world.getBlockState(pos).getBlock())) continue;
            Vec3d p = Vec3d.of(pos).subtract(cam);
            Box box = new Box(p.x, p.y, p.z, p.x + 1, p.y + 1, p.z + 1);

            matrices.push();
            VertexRendering.drawBox(matrices, buffer, box, 0.3f, 0.75f, 1f, 1f);
            matrices.pop();
        }
        consumers.draw();
    }
}

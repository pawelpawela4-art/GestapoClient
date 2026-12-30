package pl.cheaty;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PointedDripstoneBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import pl.cheaty.mixin.MinecraftClientAccessor;

public final class AutoDripstone {
    private static int cooldown;

    private AutoDripstone() {}

    public static void tick(MinecraftClient client) {
        if (cooldown > 0) cooldown--;
        if (!Cheaty.config.autoDripstone || client.player == null || client.world == null
                || client.interactionManager == null || client.currentScreen != null) return;

        // Faster placing while holding right click with dripstone.
        if (client.player.getMainHandStack().isOf(Items.POINTED_DRIPSTONE)) {
            ((MinecraftClientAccessor) client).cheaty$setItemUseCooldown(0);
        }

        // Sneaking with an item would place a block instead of opening the trapdoor.
        if (cooldown > 0 || client.player.isSneaking()
                || !(client.crosshairTarget instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return;

        BlockPos pos = hit.getBlockPos();
        for (int i = 0; i < 8 && isHanging(client.world.getBlockState(pos)); i++) pos = pos.up();

        BlockState state = client.world.getBlockState(pos);
        if (!(state.getBlock() instanceof TrapdoorBlock) || state.isOf(Blocks.IRON_TRAPDOOR)
                || state.get(TrapdoorBlock.OPEN) || !isHanging(client.world.getBlockState(pos.down()))) return;

        BlockHitResult target = new BlockHitResult(Vec3d.ofCenter(pos), Direction.DOWN, pos, false);
        client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, target);
        client.player.swingHand(Hand.MAIN_HAND);
        cooldown = 6;
    }

    private static boolean isHanging(BlockState state) {
        return state.isOf(Blocks.POINTED_DRIPSTONE)
                && state.get(PointedDripstoneBlock.VERTICAL_DIRECTION) == Direction.DOWN;
    }
}

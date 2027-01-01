package pl.cheaty.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.cheaty.Cheaty;

@Mixin(World.class)
public abstract class WorldMixin {
    // Lets a held cobweb be placed even where an entity's hitbox is in the way.
    @Inject(method = "isSpaceEmpty(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Box;)Z",
            at = @At("HEAD"), cancellable = true)
    private void cheaty$cobwebPlacer(Entity entity, Box box, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (Cheaty.config.cobwebPlacer && client.player != null
                && client.player.getMainHandStack().isOf(Items.COBWEB)
                && (Object) this == client.world) {
            cir.setReturnValue(true);
        }
    }
}

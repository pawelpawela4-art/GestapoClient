package pl.cheaty.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.cheaty.Cheaty;
import pl.cheaty.Config;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void cheaty$expand(CallbackInfoReturnable<Float> cir) {
        Entity self = (Entity) (Object) this;
        if (self.getWorld().isClient && Cheaty.config.hitbox && Cheaty.isTarget(self)) {
            cir.setReturnValue(cir.getReturnValueF() + Config.clamp(Cheaty.config.expand, 0f, 1f));
        }
    }
}

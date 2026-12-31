package com.iamkaf.bonded.mixin;
import com.iamkaf.bonded.Bonded;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Player.class)
public class ShieldBlockMixin {
    @Inject(method="hurtCurrentlyUsedShield", at=@At("HEAD"))
    private void onBlock(float damage, CallbackInfo ci) {
        if ((Object)this instanceof ServerPlayer player) Bonded.onShieldBlock(player,damage);
    }
}

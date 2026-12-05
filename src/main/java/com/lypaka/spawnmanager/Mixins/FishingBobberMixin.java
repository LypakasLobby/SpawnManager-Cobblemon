package com.lypaka.spawnmanager.Mixins;

import com.lypaka.spawnmanager.Spawners.FishSpawner;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingBobberEntity.class)
public abstract class FishingBobberMixin {

    @Shadow
    private int hookCountdown;

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void onReelIn (ItemStack stack, CallbackInfoReturnable<Integer> cir) {

        FishingBobberEntity bobber = (FishingBobberEntity) (Object) this;
        if (bobber.getWorld().isClient()) return;
        if (!(bobber.getOwner() instanceof ServerPlayerEntity player)) return;
        if (bobber.getHookedEntity() != null) return;
        if (this.hookCountdown <= 0) return;
        if (!FishSpawner.isManaged(player, bobber.getBlockPos())) return;

        boolean spawned = FishSpawner.attemptSpawn(player, bobber.getBlockPos(), "none");

        bobber.discard();
        cir.setReturnValue(spawned ? 1 : 0);

    }

}

package com.lypaka.spawnmanager.Mixins;

import com.cobblemon.mod.common.entity.fishing.PokeRodFishingBobberEntity;
import com.lypaka.spawnmanager.Spawners.FishSpawner;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PokeRodFishingBobberEntity.class)
public abstract class PokeRodFishingBobberMixin {

    @Shadow
    private int hookCountdown;

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void onReelIn (ItemStack stack, CallbackInfoReturnable<Integer> cir) {

        PokeRodFishingBobberEntity bobber = (PokeRodFishingBobberEntity) (Object) this;
        if (bobber.getWorld().isClient()) return;
        if (!(bobber.getOwner() instanceof ServerPlayerEntity player)) return;
        if (bobber.getHookedEntity() != null) return;
        if (this.hookCountdown <= 0) return;
        if (!FishSpawner.isManaged(player, bobber.getBlockPos())) return;

        String fishingRod = spawnmanager$resolveFishingRod(bobber.getPokeRodId());
        boolean spawned = FishSpawner.attemptSpawn(player, bobber.getBlockPos(), fishingRod);

        bobber.stopCastingAudio();
        bobber.setCast(false);
        bobber.discard();
        cir.setReturnValue(spawned ? 1 : 0);

    }

    @Unique
    private static String spawnmanager$resolveFishingRod (Identifier identifier) {

        if (identifier == null) return "none";

        return switch (identifier.toString()) {

            case "cobblemon:poke_rod" -> "old_rod";
            case "cobblemon:great_rod" -> "good_rod";
            case "cobblemon:ultra_rod" -> "super_rod";
            default -> identifier.toString();

        };

    }

}

package com.example.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.example.StructureOnly;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

@Mixin(PlacedFeature.class)
public class PlacedFeatureMixin {
    // Cancela los features de bioma (arboles, ores, lagos, etc.). Las estructuras NO pasan por aqui.
    @Inject(method = "placeWithBiomeCheck", at = @At("HEAD"), cancellable = true)
    private void soloestructuras$skip(WorldGenLevel level, ChunkGenerator generator, RandomSource random,
                                      BlockPos origin, CallbackInfoReturnable<Boolean> cir) {
        var key = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE).getKey((PlacedFeature) (Object) this);
        if (key == null || !StructureOnly.ALLOWED_FEATURES.contains(key.getPath())) {
            cir.setReturnValue(false);
        }
    }
}

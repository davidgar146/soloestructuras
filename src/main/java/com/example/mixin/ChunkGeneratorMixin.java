package com.example.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.StructureOnly;

import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;

@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {
    // Al terminar la decoracion del chunk (estructuras ya colocadas) se borra todo lo que no sea estructura.
    @Inject(method = "applyBiomeDecoration", at = @At("TAIL"))
    private void soloestructuras$strip(WorldGenLevel level, ChunkAccess chunk, StructureManager structures, CallbackInfo ci) {
        StructureOnly.strip(level, chunk, structures);
    }
}

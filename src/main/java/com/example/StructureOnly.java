package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public final class StructureOnly {
    private StructureOnly() {}

    /**
     * Features (placed_feature) que SÍ se dejan generar. Todo lo demas
     * (arboles, minerales, lagos, hierba...) se cancela.
     * Quita nombres de aqui si no los quieres.
     */
    public static final Set<String> ALLOWED_FEATURES = Set.of(
            "monster_room", "monster_room_deep",   // mazmorras
            "desert_well",                          // pozo del desierto
            "fossil_upper", "fossil_lower",         // fosiles
            "end_spike"                             // pilares del End
    );

    /** Si es true deja una isla de terreno natural alrededor del 0,0 para poder aparecer. */
    public static final boolean SPAWN_ISLAND = true;

    public static void strip(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
        ChunkPos cp = chunk.getPos();

        // Cajas de todas las piezas de estructura que tocan este chunk
        List<BoundingBox> boxes = new ArrayList<>();
        for (StructureStart start : structures.startsForStructure(cp, s -> true)) {
            for (StructurePiece piece : start.getPieces()) {
                BoundingBox bb = piece.getBoundingBox();
                if (bb.intersects(cp.getMinBlockX(), cp.getMinBlockZ(), cp.getMaxBlockX(), cp.getMaxBlockZ())) {
                    boxes.add(bb);
                }
            }
        }

        boolean spawnArea = SPAWN_ISLAND
                && level.getLevel().dimension() == Level.OVERWORLD
                && Math.abs(cp.getMinBlockX() >> 4) <= 1 && Math.abs(cp.getMinBlockZ() >> 4) <= 1;

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int minY = chunk.getMinY();
        int maxY = chunk.getMaxY();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = cp.getMinBlockX() + lx;
                int z = cp.getMinBlockZ() + lz;
                int surface = spawnArea ? chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz) : Integer.MIN_VALUE;

                for (int y = maxY; y >= minY; y--) {
                    if (spawnArea && y >= surface - 4) continue;     // conserva la capa superior de la isla
                    if (insideAny(boxes, x, y, z)) continue;         // conserva estructuras
                    pos.set(x, y, z);
                    if (!chunk.getBlockState(pos).isAir()) {
                        chunk.setBlockState(pos, air, 0);
                    }
                }
            }
        }
    }

    private static boolean insideAny(List<BoundingBox> boxes, int x, int y, int z) {
        for (BoundingBox bb : boxes) {
            if (bb.isInside(x, y, z)) return true;
        }
        return false;
    }
}

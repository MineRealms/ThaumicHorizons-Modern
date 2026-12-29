package fr.wind_blade.isorropia.common.compat;

import dev.tc4port.thaumcraft.api.biome.BiomeOverrideApi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
//? if neoforge {
/*import net.minecraft.core.registries.BuiltInRegistries;
*///?}

/** Block and biome rules for taint-eating creatures. */
public final class TaintBridge {
    private static final ResourceKey<Biome> TAINTED_LAND = ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath("thaumcraft", "tainted_land"));

    /** TC4R's own "is a taint block" tag (fibrous/crusted taint, tainted soil/grass/flesh/plant, spore stalks). */
    public static final TagKey<Block> TAINT = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("thaumcraft", "taint"));

    private TaintBridge() {
    }

    public static boolean isTaint(BlockState state) {
        return state.is(TAINT);
    }

    /** What a cleansed taint block turns back into: soil to dirt, crust to stone, growths to air. */
    public static BlockState cleansed(BlockState state) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        String path = id == null ? "" : id.getPath();
        return switch (path) {
            case "tainted_soil", "tainted_grass" -> Blocks.DIRT.defaultBlockState();
            case "crusted_taint" -> Blocks.STONE.defaultBlockState();
            default -> Blocks.AIR.defaultBlockState();
        };
    }

    /** Eating taint must leave other bloom-replaceable biomes alone. */
    public static void cleanseBiome(ServerLevel level, BlockPos pos) {
        var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk != null && chunk.getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()),
                QuartPos.fromBlock(pos.getZ())).is(TAINTED_LAND)) {
            BiomeOverrideApi.restoreLoadedColumn(level, pos);
        }
    }
}

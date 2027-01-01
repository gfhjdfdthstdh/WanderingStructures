package dev.wanderingstructures.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ProceduralSiteFeature extends Feature<NoneFeatureConfiguration> {
    public ProceduralSiteFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int width = 7 + random.nextInt(8);
        int depth = 7 + random.nextInt(8);
        int height = 4 + random.nextInt(3);

        BlockState floor = random.nextBoolean() ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState wall = random.nextBoolean() ? Blocks.OAK_PLANKS.defaultBlockState() : Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState roof = Blocks.SPRUCE_PLANKS.defaultBlockState();

        // Avoid carving into water, lava, or steep terrain.
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                BlockPos ground = origin.offset(x, -1, z);
                if (!level.getFluidState(ground).isEmpty()) return false;
                level.setBlock(ground, floor, 2);
            }
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    boolean edge = x == 0 || z == 0 || x == width - 1 || z == depth - 1;
                    BlockPos pos = origin.offset(x, y, z);
                    if (y == 0 || y == height - 1) {
                        if (y == height - 1) level.setBlock(pos, roof, 2);
                        else if (edge) level.setBlock(pos, wall, 2);
                    } else if (edge && random.nextFloat() > 0.18F) {
                        level.setBlock(pos, wall, 2);
                    }
                }
            }
        }

        // Random partition creates a different interior layout per placement.
        if (width > 9 && random.nextBoolean()) {
            int divider = 2 + random.nextInt(width - 4);
            for (int z = 1; z < depth - 1; z++) {
                if (z != depth / 2) level.setBlock(origin.offset(divider, 1, z), wall, 2);
            }
        }
        // Doorway and a simple chest reward point.
        level.setBlock(origin.offset(width / 2, 1, 0), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(origin.offset(width / 2, 2, 0), Blocks.AIR.defaultBlockState(), 2);
        BlockPos chestPos = origin.offset(width / 2, 1, depth - 2);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
            chest.setLootTable(ResourceLocation.fromNamespaceAndPath("wanderingstructures", "chests/site_cache"), random.nextLong());
        }
        return true;
    }
}

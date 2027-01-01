package dev.wanderingstructures.world;

import com.mojang.serialization.Codec;
import dev.wanderingstructures.entity.GuardianMob;
import dev.wanderingstructures.entity.ModEntities;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;

public record ProceduralSiteFeature(Theme theme) implements Feature {
    private static final Codec<Theme> THEME_CODEC = Codec.STRING.xmap(name -> Theme.valueOf(name.toUpperCase(java.util.Locale.ROOT)), theme -> theme.name().toLowerCase(java.util.Locale.ROOT));
    public static final MapCodec<ProceduralSiteFeature> CODEC = THEME_CODEC.fieldOf("theme").xmap(ProceduralSiteFeature::new, ProceduralSiteFeature::theme);
    public enum Theme {
        WATCHTOWER, MANOR, SHRINE, HUNTER_CAMP, OBSERVATORY, CRYPT, QUARRY, ROADSIDE_RUIN
    }
 
    @Override
    public MapCodec<ProceduralSiteFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {

        int width = switch (theme) {
            case MANOR, CRYPT -> 13 + random.nextInt(3);
            case QUARRY -> 13 + random.nextInt(4);
            case HUNTER_CAMP -> 9 + random.nextInt(4);
            default -> 7 + random.nextInt(4);
        };
        int depth = switch (theme) {
            case MANOR, CRYPT -> 11 + random.nextInt(3);
            case OBSERVATORY -> 11 + random.nextInt(3);
            case HUNTER_CAMP -> 8 + random.nextInt(3);
            default -> 7 + random.nextInt(4);
        };
        int height = switch (theme) {
            case WATCHTOWER -> 13 + random.nextInt(7);
            case MANOR -> 6 + random.nextInt(2);
            case OBSERVATORY -> 7;
            case CRYPT -> 4;
            default -> 4 + random.nextInt(3);
        };

        BlockState floor = switch (theme) {
            case SHRINE -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case CRYPT -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            case QUARRY -> Blocks.COBBLED_DEEPSLATE.defaultBlockState();
            default -> random.nextBoolean() ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        };
        BlockState wall = switch (theme) {
            case WATCHTOWER -> Blocks.COBBLED_DEEPSLATE.defaultBlockState();
            case MANOR -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            case SHRINE -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case HUNTER_CAMP -> Blocks.SPRUCE_LOG.defaultBlockState();
            case OBSERVATORY -> Blocks.STONE_BRICKS.defaultBlockState();
            case CRYPT -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            case QUARRY -> Blocks.COBBLED_DEEPSLATE.defaultBlockState();
            case ROADSIDE_RUIN -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        };
        BlockState roof = switch (theme) {
            case WATCHTOWER, CRYPT -> Blocks.DEEPSLATE_TILES.defaultBlockState();
            case MANOR, HUNTER_CAMP -> Blocks.SPRUCE_PLANKS.defaultBlockState();
            case SHRINE -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case OBSERVATORY -> Blocks.CUT_COPPER.weathering().unaffected().defaultBlockState();
            case QUARRY -> Blocks.OAK_FENCE.defaultBlockState();
            case ROADSIDE_RUIN -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        };

        if (theme == Theme.CRYPT) {
            buildCrypt(level, origin, width, depth, random);
            spawnGuardian(level, ModEntities.PRIEST.get(), origin.offset(width / 2 - 2, -23, depth / 2), random);
            if (random.nextFloat() < 0.45F) spawnGuardian(level, ModEntities.WOODLAND.get(), origin.offset(width / 2 + 2, -23, depth / 2 + 1), random);
            return true;
        }

        // Reject waterlogged or lava-covered sites before modifying terrain.
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                BlockPos ground = origin.offset(x, -1, z);
                if (!level.getFluidState(ground).isEmpty()) return false;
            }
        }

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                level.setBlock(origin.offset(x, -1, z), floor, 2);
            }
        }

        switch (theme) {
            case HUNTER_CAMP -> buildCamp(level, origin, width, depth, wall, roof, random);
            case QUARRY -> buildQuarry(level, origin, width, depth, wall, random);
            case ROADSIDE_RUIN -> buildRuin(level, origin, width, depth, wall, roof, random);
            default -> buildBuilding(level, origin, width, depth, height, wall, roof, random);
        }

        BlockPos chestPos = origin.offset(width / 2, 0, Math.max(2, depth - 2));
        if (theme == Theme.WATCHTOWER) chestPos = origin.offset(width / 2, ((height - 2) / 4) * 4 + 1, depth / 2);
        if (theme == Theme.QUARRY) chestPos = origin.offset(width - 3, 0, depth - 3);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
            chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("wanderingstructures", "chests/site_cache")), random.nextLong());
        }
        spawnSiteGuardians(level, origin, width, depth, height, random);
        return true;
    }

    private void spawnSiteGuardians(WorldGenLevel level, BlockPos origin, int width, int depth, int height, RandomSource random) {
        switch (theme) {
            case HUNTER_CAMP -> {
                spawnGuardian(level, ModEntities.HUNTER.get(), origin.offset(2, 0, 2), random);
                if (random.nextFloat() < 0.75F) spawnGuardian(level, ModEntities.WOODLAND.get(), origin.offset(width - 3, 0, depth - 3), random);
            }
            case MANOR -> {
                spawnGuardian(level, ModEntities.MANOR.get(), origin.offset(width / 2, 0, depth / 2), random);
                if (random.nextFloat() < 0.70F) spawnGuardian(level, ModEntities.HUNTER.get(), origin.offset(2, 0, depth - 3), random);
            }
            case WATCHTOWER -> spawnGuardian(level, ModEntities.TOWER.get(), origin.offset(width / 2, Math.max(1, ((height - 2) / 4) * 4 + 1), depth / 2), random);
            case SHRINE -> spawnGuardian(level, ModEntities.PRIEST.get(), origin.offset(width / 2, 0, depth / 2), random);
            case OBSERVATORY -> spawnGuardian(level, ModEntities.SKY.get(), origin.offset(width / 2, 0, depth / 2), random);
            case QUARRY -> spawnGuardian(level, ModEntities.HUNTER.get(), origin.offset(width - 3, 0, depth - 3), random);
            case ROADSIDE_RUIN -> spawnGuardian(level, ModEntities.WOODLAND.get(), origin.offset(width / 2, 0, depth / 2), random);
            case CRYPT -> { }
        }
    }

    private void spawnGuardian(WorldGenLevel level, EntityType<GuardianMob> type, BlockPos requested, RandomSource random) {
        BlockPos chosen = null;
        for (int radius = 0; radius <= 4 && chosen == null; radius++) {
            for (int dx = -radius; dx <= radius && chosen == null; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    BlockPos candidate = requested.offset(dx, 0, dz);
                    if (level.getBlockState(candidate).isAir()
                            && level.getBlockState(candidate.above()).isAir()
                            && level.getBlockState(candidate.below()).isFaceSturdy(level, candidate.below(), Direction.UP)) {
                        chosen = candidate;
                        break;
                    }
                }
            }
        }
        if (chosen == null) return;
        GuardianMob guardian = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (guardian == null) return;
        guardian.setPos(chosen.getX() + 0.5D, chosen.getY(), chosen.getZ() + 0.5D);
        guardian.setYRot(random.nextFloat() * 360.0F);
        guardian.setYHeadRot(guardian.getYRot());
        guardian.setPersistenceRequired();
        level.addFreshEntity(guardian);
    }

    private void buildBuilding(WorldGenLevel level, BlockPos origin, int width, int depth, int height,
                               BlockState wall, BlockState roof, RandomSource random) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    boolean edge = x == 0 || z == 0 || x == width - 1 || z == depth - 1;
                    BlockPos pos = origin.offset(x, y, z);
                    if (theme == Theme.WATCHTOWER && y > 0 && y % 4 == 0) {
                        if (edge || x != 1 || z != 1) level.setBlock(pos, roof, 2);
                    } else if (y == height - 1) {
                        if (edge || theme == Theme.OBSERVATORY) level.setBlock(pos, roof, 2);
                    } else if (edge && (theme != Theme.ROADSIDE_RUIN || random.nextFloat() > 0.28F)) {
                        if (y == 0 || random.nextFloat() > 0.12F) level.setBlock(pos, wall, 2);
                    }
                }
            }
        }
        // Doorway, windows and a simple interior divider.
        int doorX = width / 2;
        level.setBlock(origin.offset(doorX, 1, 0), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(origin.offset(doorX, 2, 0), Blocks.AIR.defaultBlockState(), 2);
        if (height > 4) {
            for (int y = 2; y < height - 1; y += 3) {
                level.setBlock(origin.offset(0, y, depth / 2), Blocks.GLASS_PANE.defaultBlockState(), 2);
                level.setBlock(origin.offset(width - 1, y, depth / 2), Blocks.GLASS_PANE.defaultBlockState(), 2);
            }
        }
        if (theme == Theme.WATCHTOWER) {
            for (int y = 1; y < height - 1; y++) {
                level.setBlock(origin.offset(1, y, 1), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST), 2);
            }
        } else if (width > 9 && random.nextBoolean()) {
            int divider = 2 + random.nextInt(width - 4);
            for (int z = 1; z < depth - 1; z++) {
                if (z != depth / 2) level.setBlock(origin.offset(divider, 1, z), wall, 2);
            }
        }
    }

    private void buildCrypt(WorldGenLevel level, BlockPos surface, int width, int depth, RandomSource random) {
        int cx = width / 2;
        int cz = depth / 2;
        int roomY = -19;
        int roomFloor = roomY - 5;

        // Small, visible entrance ruin at the surface.
        for (int x = cx - 2; x <= cx + 2; x++) {
            for (int z = cz - 2; z <= cz + 2; z++) {
                level.setBlock(surface.offset(x, -1, z), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
                boolean edge = Math.abs(x - cx) == 2 || Math.abs(z - cz) == 2;
                if (edge && !(x == cx && z == cz)) {
                    level.setBlock(surface.offset(x, 0, z), Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(), 2);
                    if (random.nextBoolean()) {
                        level.setBlock(surface.offset(x, 1, z), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
                    }
                }
            }
        }
        level.setBlock(surface.offset(cx, 0, cz), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(surface.offset(cx, 1, cz), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(surface.offset(cx, 0, cz + 1), Blocks.AIR.defaultBlockState(), 2);

        // A narrow ladder shaft connects the entrance to the buried chamber.
        for (int y = -1; y >= roomY; y--) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    level.setBlock(surface.offset(cx + dx, y, cz + dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
            level.setBlock(surface.offset(cx + 2, y, cz), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
            level.setBlock(surface.offset(cx + 1, y, cz), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST), 2);
            level.setBlock(surface.offset(cx, y, cz + 1), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
            level.setBlock(surface.offset(cx - 1, y, cz), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
        }

        // Fully enclosed underground hall with a clear walkable interior.
        for (int y = roomFloor; y <= roomY; y++) {
            for (int x = 2; x < width - 2; x++) {
                for (int z = 2; z < depth - 2; z++) {
                    boolean edge = x == 2 || z == 2 || x == width - 3 || z == depth - 3;
                    BlockPos pos = surface.offset(x, y, z);
                    if (y == roomFloor) {
                        level.setBlock(pos, random.nextFloat() < 0.12F
                                ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
                                : Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
                    } else if (y == roomY && !(Math.abs(x - cx) <= 1 && Math.abs(z - cz) <= 1)) {
                        level.setBlock(pos, Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
                    } else if (edge) {
                        level.setBlock(pos, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        // Pillars, a central sarcophagus and dim lighting make the room readable.
        for (int x : new int[]{3, width - 4}) {
            for (int z : new int[]{3, depth - 4}) {
                for (int y = roomFloor + 1; y < roomY; y++) {
                    level.setBlock(surface.offset(x, y, z), Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 2);
                }
                level.setBlock(surface.offset(x, roomFloor + 1, z), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
            }
        }
        level.setBlock(surface.offset(cx, roomFloor + 1, cz), Blocks.CHEST.defaultBlockState(), 2);
        BlockPos chestPos = surface.offset(cx, roomFloor + 1, cz);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
            chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                    Identifier.fromNamespaceAndPath("wanderingstructures", "chests/site_cache")), random.nextLong());
        }
        level.setBlock(surface.offset(cx, roomFloor + 1, cz - 2), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 2);
        level.setBlock(surface.offset(cx, roomFloor + 1, cz + 2), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 2);
        level.setBlock(surface.offset(cx, roomFloor + 1, cz - 1), Blocks.COBWEB.defaultBlockState(), 2);
        level.setBlock(surface.offset(cx, roomFloor + 1, cz + 1), Blocks.COBWEB.defaultBlockState(), 2);
    }

    private void buildCamp(WorldGenLevel level, BlockPos origin, int width, int depth,
                           BlockState log, BlockState roof, RandomSource random) {
        int cx = width / 2;
        int cz = depth / 2;
        for (int x : new int[]{1, width - 2}) {
            for (int z : new int[]{1, depth - 2}) {
                level.setBlock(origin.offset(x, 0, z), log, 2);
            }
        }
        for (int x = 2; x < width - 2; x++) {
            level.setBlock(origin.offset(x, 1, cz), roof, 2);
        }
        for (int z = 2; z < depth - 2; z++) {
            level.setBlock(origin.offset(cx, 1, z), roof, 2);
        }
        level.setBlock(origin.offset(cx, 0, cz), Blocks.CAMPFIRE.defaultBlockState(), 2);
        level.setBlock(origin.offset(1, 0, depth / 2), Blocks.BARREL.defaultBlockState(), 2);
        for (int i = 0; i < 4; i++) {
            int x = 1 + random.nextInt(width - 2);
            int z = 1 + random.nextInt(depth - 2);
            if (Math.abs(x - cx) + Math.abs(z - cz) > 2) {
                level.setBlock(origin.offset(x, 0, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
            }
        }
    }

    private void buildQuarry(WorldGenLevel level, BlockPos origin, int width, int depth,
                             BlockState stone, RandomSource random) {
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                if (x == 0 || z == 0 || x == width - 1 || z == depth - 1) {
                    if (random.nextFloat() > 0.22F) level.setBlock(origin.offset(x, 0, z), Blocks.OAK_FENCE.defaultBlockState(), 2);
                }
            }
        }
        for (int y = 1; y <= 3; y++) {
            for (int x = 2; x < width - 2; x++) {
                level.setBlock(origin.offset(x, -y, 2), stone, 2);
                level.setBlock(origin.offset(x, -y, depth - 3), stone, 2);
            }
        }
        level.setBlock(origin.offset(width / 2, 0, depth / 2), Blocks.ANVIL.defaultBlockState(), 2);
        level.setBlock(origin.offset(2, 0, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
    }

    private void buildRuin(WorldGenLevel level, BlockPos origin, int width, int depth,
                           BlockState wall, BlockState roof, RandomSource random) {
        for (int side = 0; side < 4; side++) {
            int length = side % 2 == 0 ? width : depth;
            for (int i = 0; i < length; i++) {
                if (random.nextFloat() < 0.62F) {
                    int x = side == 0 ? i : side == 1 ? width - 1 : side == 2 ? i : 0;
                    int z = side == 0 ? 0 : side == 1 ? i : side == 2 ? depth - 1 : i;
                    int h = 1 + random.nextInt(4);
                    for (int y = 0; y < h; y++) level.setBlock(origin.offset(x, y, z), wall, 2);
                }
            }
        }
        level.setBlock(origin.offset(width / 2, 1, depth / 2), roof, 2);
    }
}

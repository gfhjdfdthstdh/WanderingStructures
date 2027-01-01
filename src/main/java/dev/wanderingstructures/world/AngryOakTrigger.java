package dev.wanderingstructures.world;

import dev.wanderingstructures.entity.GuardianMob;
import dev.wanderingstructures.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.level.BlockEvent;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * When a player cuts a tree's leaves, the whole tree vanishes and awakens as its treant guardian.
 */
public final class AngryOakTrigger {
    private static final Map<Level, Map<BlockPos, Long>> AWAKENED_TREES = new WeakHashMap<>();
    private static final int SEARCH_RADIUS = 6;
    private static final long TREE_COOLDOWN_TICKS = 20L * 60L * 10L;
    private static final int MAX_LOGS = 512;

    private AngryOakTrigger() {}

    public static void register() {
        BlockEvent.BreakEvent.BUS.addListener(AngryOakTrigger::onBlockBreak);
    }

    private static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Player player = event.getPlayer();
        if (player == null || !player.isAlive() || !event.getState().is(BlockTags.LEAVES)) return;

        BlockPos leafPos = event.getPos();
        BlockPos nearestLog = findNearbyLog(level, leafPos);
        if (nearestLog == null) return;

        long now = level.getGameTime();
        Map<BlockPos, Long> trees = AWAKENED_TREES.computeIfAbsent(level, ignored -> new HashMap<>());
        trees.entrySet().removeIf(entry -> now - entry.getValue() > TREE_COOLDOWN_TICKS);
        for (Map.Entry<BlockPos, Long> entry : trees.entrySet()) {
            if (entry.getKey().distSqr(nearestLog) <= 16.0D) return;
        }

        GuardianMob oak = ModEntities.WOODLAND.get().create(level, EntitySpawnReason.MOB_SUMMONED);
        if (oak == null) return;

        BlockPos ground = findGroundBelowTree(level, nearestLog);
        Set<BlockPos> logs = collectConnectedLogs(level, nearestLog);
        Set<BlockPos> leaves = collectTreeLeaves(level, logs);
        // Clear foliage first and logs second, so no floating part of the tree remains.
        for (BlockPos pos : leaves) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        for (BlockPos pos : logs) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

        trees.put(nearestLog.immutable(), now);
        oak.setPos(ground.getX() + 0.5D, ground.getY() + 1.0D, ground.getZ() + 0.5D);
        oak.setYRot(level.getRandom().nextFloat() * 360.0F);
        oak.awakenAsTreeBoss(player);
        level.addFreshEntity(oak);
    }

    private static BlockPos findGroundBelowTree(ServerLevel level, BlockPos start) {
        BlockPos cursor = start;
        while (cursor.getY() > level.getMinY()) {
            BlockPos below = cursor.below();
            if (!level.getBlockState(below).isAir()
                    && !level.getBlockState(below).is(BlockTags.LOGS)
                    && !level.getBlockState(below).is(BlockTags.LEAVES)) break;
            cursor = below;
        }
        return cursor;
    }

    private static Set<BlockPos> collectConnectedLogs(ServerLevel level, BlockPos start) {
        Set<BlockPos> found = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        found.add(start.immutable());
        queue.add(start.immutable());
        while (!queue.isEmpty() && found.size() < MAX_LOGS) {
            BlockPos current = queue.removeFirst();
            for (BlockPos next : BlockPos.betweenClosed(
                    current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
                BlockPos pos = next.immutable();
                if (found.contains(pos) || Math.abs(pos.getX() - start.getX()) > 10
                        || Math.abs(pos.getZ() - start.getZ()) > 10
                        || Math.abs(pos.getY() - start.getY()) > 18) continue;
                if (level.getBlockState(pos).is(BlockTags.LOGS)) {
                    found.add(pos);
                    queue.addLast(pos);
                    if (found.size() >= MAX_LOGS) break;
                }
            }
        }
        return found;
    }

    private static Set<BlockPos> collectTreeLeaves(ServerLevel level, Set<BlockPos> logs) {
        Set<BlockPos> leaves = new HashSet<>();
        for (BlockPos log : logs) {
            for (BlockPos pos : BlockPos.betweenClosed(
                    log.offset(-4, -3, -4), log.offset(4, 3, 4))) {
                if (level.getBlockState(pos).is(BlockTags.LEAVES)) leaves.add(pos.immutable());
            }
        }
        return leaves;
    }

    private static BlockPos findNearbyLog(ServerLevel level, BlockPos center) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS),
                center.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS))) {
            if (!level.getBlockState(pos).is(BlockTags.LOGS)) continue;
            double distance = pos.distSqr(center);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos.immutable();
            }
        }
        return best;
    }
}

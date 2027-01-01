package dev.wanderingstructures.world;

import dev.wanderingstructures.entity.GuardianMob;
import dev.wanderingstructures.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.BlockEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Waking an oak guardian when a player cuts leaves from a nearby tree.
 */
public final class AngryOakTrigger {
    private static final Map<Level, Map<BlockPos, Long>> AWAKENED_TREES = new WeakHashMap<>();
    private static final int SEARCH_RADIUS = 6;
    private static final long TREE_COOLDOWN_TICKS = 20L * 60L * 10L;

    private AngryOakTrigger() {
    }

    public static void register() {
        BlockEvent.BreakEvent.BUS.addListener(AngryOakTrigger::onBlockBreak);
    }

    private static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Player player = event.getPlayer();
        if (player == null || !player.isAlive()) return;
        if (!event.getState().is(BlockTags.LEAVES)) return;

        BlockPos leafPos = event.getPos();
        BlockPos nearestLog = findNearbyLog(level, leafPos);
        if (nearestLog == null) return;

        long now = level.getGameTime();
        Map<BlockPos, Long> trees = AWAKENED_TREES.computeIfAbsent(level, ignored -> new HashMap<>());
        trees.entrySet().removeIf(entry -> now - entry.getValue() > TREE_COOLDOWN_TICKS);
        for (Map.Entry<BlockPos, Long> entry : trees.entrySet()) {
            if (entry.getKey().distSqr(nearestLog) <= 16.0D) return;
        }
        trees.put(nearestLog.immutable(), now);

        GuardianMob oak = ModEntities.WOODLAND.get().create(level, EntitySpawnReason.MOB_SUMMONED);
        if (oak == null) return;

        oak.setPos(nearestLog.getX() + 0.5D, nearestLog.getY() + 1.0D, nearestLog.getZ() + 0.5D);
        oak.setYRot(level.getRandom().nextFloat() * 360.0F);
        oak.awakenAsTreeBoss(player);
        level.addFreshEntity(oak);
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

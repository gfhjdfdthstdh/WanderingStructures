package dev.wanderingstructures.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Makes the specific passive animal hit by a player retaliate.
 * The behavior is attached only after that animal is attacked.
 */
public final class PassiveMobRetaliation {
    private static final Set<Mob> REGISTERED = Collections.newSetFromMap(new WeakHashMap<>());

    private PassiveMobRetaliation() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(PassiveMobRetaliation::onLivingHurt);
    }

    private static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Mob animal)) return;
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (!isSupportedAnimal(animal.getType())) return;
        if (animal.level().isClientSide() || !animal.isAlive()) return;

        if (REGISTERED.add(animal)) {
            animal.goalSelector.addGoal(0, new RetaliateGoal(animal));
        }
        animal.setTarget(player);
    }

    private static boolean isSupportedAnimal(EntityType<?> type) {
        return type == EntityType.COW
                || type == EntityType.SHEEP
                || type == EntityType.PIG
                || type == EntityType.CHICKEN
                || type == EntityType.HORSE;
    }

    private static final class RetaliateGoal extends Goal {
        private final Mob animal;
        private int attackCooldown;

        private RetaliateGoal(Mob animal) {
            this.animal = animal;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return animal.isAlive() && animal.getTarget() instanceof Player player && player.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            if (!(animal.getTarget() instanceof Player player)) return false;
            return animal.isAlive() && player.isAlive() && animal.distanceToSqr(player) <= 32.0D * 32.0D;
        }

        @Override
        public void start() {
            attackCooldown = 0;
        }

        @Override
        public void tick() {
            if (!(animal.getTarget() instanceof Player player)) return;

            animal.getLookControl().setLookAt(player, 30.0F, 30.0F);
            animal.getNavigation().moveTo(player, 1.15D);

            if (attackCooldown > 0) attackCooldown--;
            if (animal.distanceToSqr(player) <= 2.6D && attackCooldown <= 0
                    && animal.level() instanceof ServerLevel serverLevel) {
                animal.swing(InteractionHand.MAIN_HAND);
                player.hurtServer(serverLevel, animal.damageSources().mobAttack(animal), attackDamage());
                Vec3 away = player.position().subtract(animal.position()).normalize();
                player.knockback(0.35D, away.x, away.z);
                attackCooldown = 22;
            }
        }

        @Override
        public void stop() {
            animal.getNavigation().stop();
            if (animal.getTarget() instanceof Player player
                    && (!player.isAlive() || animal.distanceToSqr(player) > 32.0D * 32.0D)) {
                animal.setTarget(null);
            }
        }

        private float attackDamage() {
            if (animal.getType() == EntityType.CHICKEN) return 1.0F;
            if (animal.getType() == EntityType.HORSE) return 3.0F;
            return 2.0F;
        }
    }
}

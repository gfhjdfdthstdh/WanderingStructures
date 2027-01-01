package dev.wanderingstructures.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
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
        LivingHurtEvent.BUS.addListener(PassiveMobRetaliation::onLivingHurt);
    }

    private static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Mob animal)) return;
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (!isSupportedAnimal(animal)) return;
        if (animal.level().isClientSide() || !animal.isAlive()) return;

        if (REGISTERED.add(animal)) {
            animal.goalSelector.addGoal(0, new RetaliateGoal(animal));
        }
        animal.setTarget(player);
    }

    private static boolean isSupportedAnimal(Mob animal) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType()).getPath();
        return id.equals("cow") || id.equals("sheep") || id.equals("pig")
                || id.equals("chicken") || id.equals("horse");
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
                player.hurtServer(serverLevel, animal.damageSources().mobAttack(animal), attackDamage());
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
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType()).getPath();
            if (id.equals("chicken")) return 1.0F;
            if (id.equals("horse")) return 3.0F;
            return 2.0F;
        }
    }
}

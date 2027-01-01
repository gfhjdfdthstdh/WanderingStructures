package dev.wanderingstructures.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.ResourceLocation;
import dev.wanderingstructures.WanderingStructures;

public class GuardianMob extends Monster {
    private final GuardianRole role;

    public GuardianRole getRole() {
        return role;
    }
    private int specialCooldown;
    private boolean distanceScaled;

    public GuardianMob(EntityType<? extends Monster> type, Level level, GuardianRole role) {
        super(type, level);
        this.role = role;
        this.xpReward = role == GuardianRole.TOWER ? 35 : 12;
    }

    public static AttributeSupplier.Builder createAttributes(GuardianRole role) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, role.health)
                .add(Attributes.MOVEMENT_SPEED, role.speed)
                .add(Attributes.ATTACK_DAMAGE, role.damage)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ARMOR, role == GuardianRole.MANOR || role == GuardianRole.TOWER ? 8.0 : 2.0)
                .add(Attributes.SCALE, role.scale);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, false));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !isAlive()) return;

        if (!distanceScaled && tickCount > 1) {
            double distance = Math.sqrt(blockPosition().distToCenterSqr(level().getSharedSpawnPos().getCenter()));
            double multiplier = 1.0D + Math.min(1.5D, distance / 6000.0D);
            scaleAttribute(Attributes.MAX_HEALTH, role.health * multiplier);
            scaleAttribute(Attributes.ATTACK_DAMAGE, role.damage * multiplier);
            scaleAttribute(Attributes.ARMOR, (role == GuardianRole.MANOR || role == GuardianRole.TOWER ? 8.0D : 2.0D) * (0.75D + multiplier * 0.25D));
            scaleAttribute(Attributes.SCALE, role.scale * (0.9D + multiplier * 0.1D));
            setHealth(getMaxHealth());
            distanceScaled = true;
        }

        Player target = getTarget() instanceof Player p ? p : null;
        if (target == null) return;

        double distance = distanceToSqr(target);
        if (role == GuardianRole.HUNTER && distance < 49.0D) {
            Vec3 away = position().subtract(target.position()).normalize().scale(0.12);
            setDeltaMovement(getDeltaMovement().add(away.x, 0, away.z));
        }
        if (role == GuardianRole.WOODLAND && distance < 100.0D && tickCount % 45 == 0) {
            Vec3 side = target.getLookAngle().cross(new Vec3(0, 1, 0)).normalize().scale(random.nextBoolean() ? 0.45 : -0.45);
            setDeltaMovement(getDeltaMovement().add(side.x, 0.05, side.z));
        }
        if (role == GuardianRole.SKY && tickCount % 50 == 0 && distance < 400.0D) {
            setDeltaMovement(getDeltaMovement().add(0, 0.65, 0));
            getNavigation().moveTo(target, 1.45D);
        }
        if (role == GuardianRole.PRIEST && specialCooldown-- <= 0 && distance < 144.0D) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
            if (random.nextFloat() < 0.35F) target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
            specialCooldown = 160;
        }
        if (role == GuardianRole.MANOR && getHealth() < getMaxHealth() * 0.35F && specialCooldown-- <= 0) {
            for (int i = 0; i < 2; i++) {
                GuardianMob reinforcement = ModEntities.WOODLAND.get().create(level());
                if (reinforcement != null) {
                    reinforcement.moveTo(getX() + random.nextInt(5) - 2, getY(), getZ() + random.nextInt(5) - 2, random.nextFloat() * 360, 0);
                    level().addFreshEntity(reinforcement);
                }
            }
            specialCooldown = 500;
        }
        if (role == GuardianRole.TOWER) {
            double ratio = getHealth() / getMaxHealth();
            if (ratio < 0.66 && tickCount % 100 == 0) setDeltaMovement(getDeltaMovement().add(0, 0.45, 0));
            if (ratio < 0.33 && tickCount % 70 == 0) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
                target.hurt(damageSources().mobAttack(this), 3.0F);
            }
        }
    }

    private void scaleAttribute(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
        AttributeInstance instance = getAttribute(attribute);
        if (instance != null) instance.setBaseValue(value);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && role == GuardianRole.PRIEST && !level().isClientSide && random.nextFloat() < 0.18F) {
            teleportTo(getX() + random.nextInt(9) - 4, getY(), getZ() + random.nextInt(9) - 4);
        }
        return hurt;
    }


    @Override
    protected ResourceLocation getDefaultLootTable() {
        String table = switch (role) {
            case HUNTER -> "hunter";
            case WOODLAND -> "woodland_avenger";
            case MANOR -> "manor_guard";
            case TOWER -> "tower_lord";
            case SKY -> "sky_sentinel";
            case PRIEST -> "dark_priest";
        };
        return ResourceLocation.fromNamespaceAndPath(WanderingStructures.MOD_ID, "entities/" + table);
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }
}

package dev.wanderingstructures.entity;

import dev.wanderingstructures.WanderingStructures;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WanderingStructures.MOD_ID);

    public static final RegistryObject<EntityType<GuardianMob>> HUNTER = register("hunter", GuardianRole.HUNTER);
    public static final RegistryObject<EntityType<GuardianMob>> WOODLAND = register("woodland_avenger", GuardianRole.WOODLAND);
    public static final RegistryObject<EntityType<GuardianMob>> MANOR = register("manor_guard", GuardianRole.MANOR);
    public static final RegistryObject<EntityType<GuardianMob>> TOWER = register("tower_lord", GuardianRole.TOWER);
    public static final RegistryObject<EntityType<GuardianMob>> SKY = register("sky_sentinel", GuardianRole.SKY);
    public static final RegistryObject<EntityType<GuardianMob>> PRIEST = register("dark_priest", GuardianRole.PRIEST);

    private static RegistryObject<EntityType<GuardianMob>> register(String name, GuardianRole role) {
        return TYPES.register(name, () -> EntityType.Builder
                .of((EntityType.EntityFactory<GuardianMob>) (type, level) -> new GuardianMob(type, level, role),
                        MobCategory.MONSTER)
                .sized(0.72F, 1.95F)
                .clientTrackingRange(10)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WanderingStructures.MOD_ID, name))));
    }

    public static void register(BusGroup bus) {
        TYPES.register(bus);
        EntityAttributeCreationEvent.BUS.addListener(ModEntities::registerAttributes);
        SpawnPlacementRegisterEvent.BUS.addListener(ModEntities::registerSpawnPlacements);
    }

    private static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(HUNTER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(WOODLAND.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(MANOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(TOWER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(SKY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(PRIEST.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(HUNTER.get(), GuardianMob.createAttributes(GuardianRole.HUNTER).build());
        event.put(WOODLAND.get(), GuardianMob.createAttributes(GuardianRole.WOODLAND).build());
        event.put(MANOR.get(), GuardianMob.createAttributes(GuardianRole.MANOR).build());
        event.put(TOWER.get(), GuardianMob.createAttributes(GuardianRole.TOWER).build());
        event.put(SKY.get(), GuardianMob.createAttributes(GuardianRole.SKY).build());
        event.put(PRIEST.get(), GuardianMob.createAttributes(GuardianRole.PRIEST).build());
    }

    private ModEntities() {}
}

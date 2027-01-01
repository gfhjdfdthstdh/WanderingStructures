package dev.wanderingstructures.world;

import dev.wanderingstructures.WanderingStructures;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures {
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, WanderingStructures.MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> WATCHTOWER = register("watchtower", ProceduralSiteFeature.Theme.WATCHTOWER);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> MANOR = register("manor", ProceduralSiteFeature.Theme.MANOR);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> SHRINE = register("shrine", ProceduralSiteFeature.Theme.SHRINE);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> HUNTER_CAMP = register("hunter_camp", ProceduralSiteFeature.Theme.HUNTER_CAMP);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> OBSERVATORY = register("observatory", ProceduralSiteFeature.Theme.OBSERVATORY);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> CRYPT = register("crypt", ProceduralSiteFeature.Theme.CRYPT);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> QUARRY = register("quarry", ProceduralSiteFeature.Theme.QUARRY);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> ROADSIDE_RUIN = register("roadside_ruin", ProceduralSiteFeature.Theme.ROADSIDE_RUIN);

    private static RegistryObject<Feature<NoneFeatureConfiguration>> register(String name, ProceduralSiteFeature.Theme theme) {
        return FEATURES.register(name, () -> new ProceduralSiteFeature(NoneFeatureConfiguration.CODEC, theme));
    }

    public static void register(IEventBus bus) {
        FEATURES.register(bus);
    }

    private ModFeatures() {}
}

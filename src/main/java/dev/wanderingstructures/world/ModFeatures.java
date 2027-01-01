package dev.wanderingstructures.world;

import dev.wanderingstructures.WanderingStructures;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures {
    private static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_TYPES =
            DeferredRegister.create(Registries.FEATURE_TYPE, WanderingStructures.MOD_ID);

    public static final RegistryObject<MapCodec<ProceduralSiteFeature>> PROCEDURAL_SITE =
            FEATURE_TYPES.register("procedural_site", () -> ProceduralSiteFeature.CODEC);

    public static void register(BusGroup bus) {
        FEATURE_TYPES.register(bus);
    }

    private ModFeatures() {}
}

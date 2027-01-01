package dev.wanderingstructures;

import dev.wanderingstructures.entity.ModEntities;
import dev.wanderingstructures.world.ModFeatures;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(WanderingStructures.MOD_ID)
public final class WanderingStructures {
    public static final String MOD_ID = "wanderingstructures";

    public WanderingStructures() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.register(modBus);
        ModFeatures.register(modBus);
    }
}

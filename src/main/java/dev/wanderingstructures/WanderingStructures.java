package dev.wanderingstructures;

import dev.wanderingstructures.entity.ModEntities;
import dev.wanderingstructures.entity.PassiveMobRetaliation;
import dev.wanderingstructures.world.ModFeatures;
import dev.wanderingstructures.world.AngryOakTrigger;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(WanderingStructures.MOD_ID)
public final class WanderingStructures {
    public static final String MOD_ID = "wanderingstructures";

    public WanderingStructures(FMLJavaModLoadingContext context) {
        BusGroup modBus = context.getModBusGroup();
        ModEntities.register(modBus);
        ModFeatures.register(modBus);
        PassiveMobRetaliation.register();
        AngryOakTrigger.register();
    }
}

package dev.wanderingstructures.client;

import dev.wanderingstructures.WanderingStructures;
import dev.wanderingstructures.entity.GuardianMob;
import dev.wanderingstructures.entity.ModEntities;
import dev.wanderingstructures.entity.GuardianRole;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WanderingStructures.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GuardianRenderers {
    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.HUNTER.get(), GuardianRenderers::create);
        event.registerEntityRenderer(ModEntities.WOODLAND.get(), GuardianRenderers::create);
        event.registerEntityRenderer(ModEntities.MANOR.get(), GuardianRenderers::create);
        event.registerEntityRenderer(ModEntities.TOWER.get(), GuardianRenderers::create);
        event.registerEntityRenderer(ModEntities.SKY.get(), GuardianRenderers::create);
        event.registerEntityRenderer(ModEntities.PRIEST.get(), GuardianRenderers::create);
    }

    private static MobRenderer<GuardianMob, HumanoidModel<GuardianMob>> create(EntityRendererProvider.Context context) {
        return new MobRenderer<>(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F) {
            @Override
            public ResourceLocation getTextureLocation(GuardianMob entity) {
                String texture = switch (entity.getRole()) {
                    case HUNTER -> "textures/entity/illager/pillager.png";
                    case WOODLAND -> "textures/entity/zombie_villager/zombie_villager.png";
                    case MANOR -> "textures/entity/illager/vindicator.png";
                    case TOWER -> "textures/entity/illager/evoker.png";
                    case SKY -> "textures/entity/skeleton/stray.png";
                    case PRIEST -> "textures/entity/witch.png";
                };
                return ResourceLocation.withDefaultNamespace(texture);
            }
        };
    }

    private GuardianRenderers() {}
}

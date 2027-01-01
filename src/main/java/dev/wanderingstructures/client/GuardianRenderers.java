package dev.wanderingstructures.client;

import dev.wanderingstructures.WanderingStructures;
import dev.wanderingstructures.entity.GuardianMob;
import dev.wanderingstructures.entity.GuardianRole;
import dev.wanderingstructures.entity.ModEntities;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WanderingStructures.MOD_ID, value = Dist.CLIENT)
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

    private static HumanoidMobRenderer<GuardianMob, GuardianRenderState, HumanoidModel<GuardianRenderState>> create(EntityRendererProvider.Context context) {
        return new HumanoidMobRenderer<>(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F) {
            @Override
            public GuardianRenderState createRenderState() {
                return new GuardianRenderState();
            }

            @Override
            public void extractRenderState(GuardianMob entity, GuardianRenderState state, float partialTicks) {
                super.extractRenderState(entity, state, partialTicks);
                state.role = entity.getRole();
            }

            @Override
            public Identifier getTextureLocation(GuardianRenderState state) {
                String texture = switch (state.role) {
                    case HUNTER -> "textures/entity/illager/pillager.png";
                    case WOODLAND -> "textures/entity/zombie_villager/zombie_villager.png";
                    case MANOR -> "textures/entity/illager/vindicator.png";
                    case TOWER -> "textures/entity/illager/evoker.png";
                    case SKY -> "textures/entity/skeleton/stray.png";
                    case PRIEST -> "textures/entity/witch.png";
                };
                return Identifier.withDefaultNamespace(texture);
            }
        };
    }

    private static final class GuardianRenderState extends HumanoidRenderState {
        private GuardianRole role = GuardianRole.HUNTER;
    }

    private GuardianRenderers() {}
}

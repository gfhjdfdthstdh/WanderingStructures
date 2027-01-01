package dev.wanderingstructures.client;

import dev.wanderingstructures.WanderingStructures;
import dev.wanderingstructures.entity.GuardianMob;
import dev.wanderingstructures.entity.ModEntities;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WanderingStructures.MOD_ID, value = Dist.CLIENT)
public final class GuardianRenderers {
    private static final ModelLayerLocation GUARDIAN_LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(WanderingStructures.MOD_ID, "guardian"), "main");

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GUARDIAN_LAYER, GuardianModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.HUNTER.get(), GuardianRenderers::create);
        event.registerEntityRenderer(ModEntities.WOODLAND.get(), GuardianRenderers::create);
        event.registerEntityRenderer(ModEntities.MANOR.get(), GuardianRenderers::create);
        event.registerEntityRenderer(ModEntities.TOWER.get(), GuardianRenderers::create);
        event.registerEntityRenderer(ModEntities.SKY.get(), GuardianRenderers::create);
        event.registerEntityRenderer(ModEntities.PRIEST.get(), GuardianRenderers::create);
    }

    private static HumanoidMobRenderer<GuardianMob, GuardianModel.RenderState, GuardianModel> create(EntityRendererProvider.Context context) {
        return new HumanoidMobRenderer<>(context, new GuardianModel(context.bakeLayer(GUARDIAN_LAYER)), 0.48F) {
            @Override public GuardianModel.RenderState createRenderState() { return new GuardianModel.RenderState(); }
            @Override public void extractRenderState(GuardianMob entity, GuardianModel.RenderState state, float partialTicks) {
                super.extractRenderState(entity, state, partialTicks);
                state.role = entity.getRole();
                state.treeBoss = entity.isTreeBoss();
            }
            @Override public Identifier getTextureLocation(GuardianModel.RenderState state) {
                if (state.treeBoss) {
                    return Identifier.fromNamespaceAndPath(WanderingStructures.MOD_ID, "textures/entity/angry_oak.png");
                }
                String texture = switch (state.role) {
                    case HUNTER -> "hunter";
                    case WOODLAND -> "woodland_avenger";
                    case MANOR -> "manor_guard";
                    case TOWER -> "tower_lord";
                    case SKY -> "sky_sentinel";
                    case PRIEST -> "dark_priest";
                };
                return Identifier.fromNamespaceAndPath(WanderingStructures.MOD_ID, "textures/entity/" + texture + ".png");
            }
        };
    }
    private GuardianRenderers() {}
}

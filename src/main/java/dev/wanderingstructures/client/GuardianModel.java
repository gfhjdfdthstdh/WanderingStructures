package dev.wanderingstructures.client;

import dev.wanderingstructures.entity.GuardianRole;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public final class GuardianModel extends HumanoidModel<GuardianModel.RenderState> {
    private final ModelPart treeHead;
    private final ModelPart treeTrunk;
    private final ModelPart branchLeft;
    private final ModelPart branchRight;
    private final ModelPart rootLeft;
    private final ModelPart rootRight;

    public GuardianModel(ModelPart root) {
        super(root);
        treeHead = root.getChild("tree_head");
        treeTrunk = root.getChild("tree_trunk");
        branchLeft = root.getChild("branch_left");
        branchRight = root.getChild("branch_right");
        rootLeft = root.getChild("root_left");
        rootRight = root.getChild("root_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.35F))
                        .texOffs(48, 0).addBox(-4.0F, -2.0F, -4.55F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.18F))
                        .texOffs(48, 8).addBox(-1.0F, -4.0F, -5.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.12F)),
                PartPose.ZERO);
        head.addOrReplaceChild("hood_rim", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-4.5F, -8.3F, -4.5F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 32)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.48F)), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.18F))
                .texOffs(20, 20).addBox(-5.0F, 0.0F, -2.5F, 10.0F, 4.0F, 5.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 0)
                .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 32)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.18F)), PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 32)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.18F)), PartPose.offset(1.9F, 12.0F, 0.0F));

        // Dedicated angry-oak silhouette: broad gnarled crown, thick trunk,
        // crooked branch-arms and chunky root-feet. Not a humanoid reskin.
        CubeDeformation bark = new CubeDeformation(0.10F);

        root.addOrReplaceChild("tree_head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -8.0F, -5.0F, 12.0F, 9.0F, 10.0F, bark)
                .texOffs(0, 20).addBox(-7.0F, -7.0F, -5.5F, 14.0F, 3.0F, 11.0F, bark)
                .texOffs(40, 0).addBox(-5.0F, -12.0F, -3.0F, 3.0F, 6.0F, 3.0F, bark)
                .texOffs(40, 10).addBox(2.0F, -13.0F, -3.0F, 3.0F, 7.0F, 3.0F, bark),
                PartPose.offset(0.0F, -11.0F, 0.0F));

        root.addOrReplaceChild("tree_trunk", CubeListBuilder.create()
                .texOffs(20, 34).addBox(-6.0F, -10.0F, -4.5F, 12.0F, 21.0F, 9.0F, bark)
                .texOffs(0, 36).addBox(-7.0F, -4.0F, -5.0F, 14.0F, 7.0F, 10.0F, bark),
                PartPose.ZERO);

        root.addOrReplaceChild("branch_left", CubeListBuilder.create()
                .texOffs(40, 20).addBox(-2.0F, -2.0F, -2.5F, 5.0F, 15.0F, 5.0F, bark)
                .texOffs(0, 54).addBox(-7.0F, -7.0F, -2.0F, 7.0F, 5.0F, 4.0F, bark)
                .texOffs(24, 54).addBox(-10.0F, -11.0F, -1.5F, 5.0F, 5.0F, 3.0F, bark),
                PartPose.offset(-6.0F, -5.0F, 0.0F));

        root.addOrReplaceChild("branch_right", CubeListBuilder.create()
                .texOffs(40, 40).addBox(-3.0F, -2.0F, -2.5F, 5.0F, 15.0F, 5.0F, bark)
                .texOffs(0, 54).addBox(0.0F, -8.0F, -2.0F, 7.0F, 5.0F, 4.0F, bark)
                .texOffs(24, 54).addBox(5.0F, -12.0F, -1.5F, 5.0F, 5.0F, 3.0F, bark),
                PartPose.offset(6.0F, -5.0F, 0.0F));

        root.addOrReplaceChild("root_left", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-5.0F, 0.0F, -3.0F, 8.0F, 5.0F, 6.0F, bark)
                .texOffs(40, 54).addBox(-8.0F, 3.0F, -2.5F, 7.0F, 3.0F, 5.0F, bark),
                PartPose.offset(-3.0F, 9.0F, 0.0F));

        root.addOrReplaceChild("root_right", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-3.0F, 0.0F, -3.0F, 8.0F, 5.0F, 6.0F, bark)
                .texOffs(40, 54).addBox(1.0F, 3.0F, -2.5F, 7.0F, 3.0F, 5.0F, bark),
                PartPose.offset(3.0F, 9.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RenderState state) {
        super.setupAnim(state);
        boolean tree = state.treeBoss;
        head.visible = !tree;
        body.visible = !tree;
        rightArm.visible = !tree;
        leftArm.visible = !tree;
        rightLeg.visible = !tree;
        leftLeg.visible = !tree;
        treeHead.visible = tree;
        treeTrunk.visible = tree;
        branchLeft.visible = tree;
        branchRight.visible = tree;
        rootLeft.visible = tree;
        rootRight.visible = tree;
        if (tree) {
            branchLeft.xRot = -0.12F;
            branchRight.xRot = -0.12F;
            branchLeft.zRot = 0.28F;
            branchRight.zRot = -0.28F;
        }
    }

    public static final class RenderState extends HumanoidRenderState {
        public GuardianRole role = GuardianRole.HUNTER;
        public boolean treeBoss;
    }
}

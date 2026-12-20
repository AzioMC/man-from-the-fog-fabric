package dev.azio.man.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** The Man's body, converted from the original GeckoLib model. Texture layout was re-packed into vanilla box UVs. */
public class ManModel extends EntityModel<ManRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("man", "man"), "main");

	private final ModelPart leftLeg;
	private final ModelPart rightLeg;
	private final ModelPart leftLowerLeg;
	private final ModelPart rightLowerLeg;
	private final ModelPart leftArm;
	private final ModelPart rightArm;
	private final ModelPart head;
	private final ModelPart neck;

	public ManModel(ModelPart root) {
		super(root);
		this.leftLeg = root.getChild("torso").getChild("left_leg");
		this.rightLeg = root.getChild("torso").getChild("right_leg");
		this.leftLowerLeg = root.getChild("torso").getChild("left_leg").getChild("bone7");
		this.rightLowerLeg = root.getChild("torso").getChild("right_leg").getChild("bone8");
		this.leftArm = root.getChild("torso").getChild("body").getChild("bone").getChild("left_arm");
		this.rightArm = root.getChild("torso").getChild("body").getChild("bone").getChild("left_arm2");
		this.head = root.getChild("torso").getChild("body").getChild("bone").getChild("neck").getChild("bone14").getChild("h_head");
		this.neck = root.getChild("torso").getChild("body").getChild("bone").getChild("neck");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_torso = root.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0F, 24F, 0F));
		PartDefinition p_body = p_torso.addOrReplaceChild("body", CubeListBuilder.create().texOffs(66, 0).addBox(-4F, -7.825F, -1.3F, 8F, 10F, 4F), PartPose.offset(0F, -24.725F, 0F));
		PartDefinition p_bone = p_body.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(19, 26).addBox(-4F, -9.675F, -1.3F, 8F, 7F, 4F), PartPose.offset(0F, -5.175F, 0F));
		PartDefinition p_neck = p_bone.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(65, 26).addBox(-1.5F, -5.8F, -1.3F, 3F, 5F, 3F), PartPose.offset(0F, -8.9F, 0F));
		PartDefinition p_bone14 = p_neck.addOrReplaceChild("bone14", CubeListBuilder.create().texOffs(78, 26).addBox(-1.5F, -5.1F, -1.6F, 3F, 5F, 3F), PartPose.offset(0F, -5.7F, 0.3F));
		PartDefinition p_h_head = p_bone14.addOrReplaceChild("h_head", CubeListBuilder.create().texOffs(44, 26).addBox(-2.5F, -1.85F, -5.175F, 5F, 6F, 5F), PartPose.offset(0F, -4.9F, 0.125F));
		PartDefinition p_h_jaw = p_h_head.addOrReplaceChild("h_jaw", CubeListBuilder.create().texOffs(0, 26).addBox(-2.5F, -5.1875F, -5.0125F, 5F, 9F, 4F), PartPose.offset(0F, 9.2875F, 0.4125F));
		PartDefinition p_left_arm = p_bone.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(22, 0).addBox(0.05F, -2.075F, -1.15F, 2F, 12F, 3F), PartPose.offset(4.025F, -6.025F, 0F));
		PartDefinition p_bone2 = p_left_arm.addOrReplaceChild("bone2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.1F, 0F, -1.15F, 2F, 22F, 3F), PartPose.offset(1.15F, 9.925F, 0F));
		PartDefinition p_bone3 = p_bone2.addOrReplaceChild("bone3", CubeListBuilder.create().texOffs(91, 26).addBox(-0.425F, 0F, -0.575F, 1F, 4.5F, 1F), PartPose.offset(1.15F, 21.825F, 1.725F));
		PartDefinition p_bone5 = p_bone2.addOrReplaceChild("bone5", CubeListBuilder.create().texOffs(96, 26).addBox(-0.425F, 0F, -0.575F, 1F, 4.5F, 1F), PartPose.offset(1.15F, 21.825F, -0.575F));
		PartDefinition p_bone4 = p_bone2.addOrReplaceChild("bone4", CubeListBuilder.create().texOffs(101, 26).addBox(-0.425F, 0F, -0.575F, 1F, 4.5F, 1F), PartPose.offset(1.15F, 21.825F, 0.575F));
		PartDefinition p_bone6 = p_bone2.addOrReplaceChild("bone6", CubeListBuilder.create().texOffs(106, 26).addBox(-0.425F, 0F, -0.575F, 1F, 4.5F, 1F), PartPose.offset(-1.15F, 21.825F, -0.575F));
		PartDefinition p_left_arm2 = p_bone.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(33, 0).addBox(-2F, -2.075F, -1.15F, 2F, 12F, 3F), PartPose.offset(-4.025F, -6.025F, 0F));
		PartDefinition p_bone9 = p_left_arm2.addOrReplaceChild("bone9", CubeListBuilder.create().texOffs(11, 0).addBox(-0.85F, 0F, -1.15F, 2F, 22F, 3F), PartPose.offset(-1.15F, 9.925F, 0F));
		PartDefinition p_bone13 = p_bone9.addOrReplaceChild("bone13", CubeListBuilder.create().texOffs(111, 26).addBox(-0.425F, -0.15F, -0.575F, 1F, 4.5F, 1F), PartPose.offset(1.15F, 21.825F, -0.575F));
		PartDefinition p_bone10 = p_bone9.addOrReplaceChild("bone10", CubeListBuilder.create().texOffs(116, 26).addBox(-0.425F, 0F, -0.575F, 1F, 4.5F, 1F), PartPose.offset(-1.15F, 21.825F, 1.725F));
		PartDefinition p_bone11 = p_bone9.addOrReplaceChild("bone11", CubeListBuilder.create().texOffs(121, 26).addBox(-0.425F, 0F, -0.575F, 1F, 4.5F, 1F), PartPose.offset(-1.15F, 21.825F, 0.575F));
		PartDefinition p_bone12 = p_bone9.addOrReplaceChild("bone12", CubeListBuilder.create().texOffs(0, 40).addBox(-0.425F, 0F, -0.575F, 1F, 4.5F, 1F), PartPose.offset(-1.15F, 21.825F, -0.575F));
		PartDefinition p_right_leg = p_torso.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(91, 0).addBox(-1.1F, -0.375F, -1.15F, 2F, 11F, 3F), PartPose.offset(-2.3F, -22.55F, 0F));
		PartDefinition p_bone8 = p_right_leg.addOrReplaceChild("bone8", CubeListBuilder.create().texOffs(44, 0).addBox(-1.1F, -1.075F, -1.15F, 2F, 12F, 3F), PartPose.offset(0F, 11.625F, 0F));
		PartDefinition p_left_leg = p_torso.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(102, 0).addBox(-0.85F, -0.375F, -1.15F, 2F, 11F, 3F), PartPose.offset(2.3F, -22.55F, 0F));
		PartDefinition p_bone7 = p_left_leg.addOrReplaceChild("bone7", CubeListBuilder.create().texOffs(55, 0).addBox(-0.85F, -1.075F, -1.15F, 2F, 12F, 3F), PartPose.offset(0F, 11.625F, 0F));
		return LayerDefinition.create(mesh, 128, 47);
	}

	@Override
	public void setupAnim(ManRenderState state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float amp = Math.min(1.0F, state.walkAnimationSpeed);
		float swing = Mth.cos(pos * 0.6662F);

		this.rightLeg.xRot = swing * 1.1F * amp;
		this.leftLeg.xRot = -swing * 1.1F * amp;
		this.rightLowerLeg.xRot = Math.max(0.0F, -swing) * 0.6F * amp;
		this.leftLowerLeg.xRot = Math.max(0.0F, swing) * 0.6F * amp;

		if (state.aggressive) {
			// arms stretched out in front while chasing
			this.rightArm.xRot = -1.45F + swing * 0.15F * amp;
			this.leftArm.xRot = -1.45F - swing * 0.15F * amp;
		} else {
			this.rightArm.xRot = -swing * 0.5F * amp;
			this.leftArm.xRot = swing * 0.5F * amp;
		}

		this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
		this.head.xRot = state.xRot * ((float) Math.PI / 180.0F);
	}
}

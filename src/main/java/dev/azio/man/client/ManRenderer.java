package dev.azio.man.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import dev.azio.man.AggressiveManEntity;
import net.minecraft.world.entity.Mob;

/** Renders both the standing and the chasing Man (same model and texture, different pose). */
public class ManRenderer<T extends Mob> extends MobRenderer<T, ManRenderState, ManModel> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("man", "textures/entity/man.png");

	public ManRenderer(EntityRendererProvider.Context context) {
		super(context, new ManModel(context.bakeLayer(ManModel.LAYER)), 0.5F);
	}

	@Override
	public ManRenderState createRenderState() {
		return new ManRenderState();
	}

	@Override
	public Identifier getTextureLocation(ManRenderState state) {
		return TEXTURE;
	}

	@Override
	public void extractRenderState(T entity, ManRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.aggressive = entity.isAggressive();
		state.inWater = entity.isInWater();
		state.climbing = entity instanceof AggressiveManEntity man && man.isClimbingAnimation();
		state.moving = state.walkAnimationSpeed > 0.04F;
	}
}

package dev.azio.man.client;

import net.minecraft.client.model.geom.ModelPart;

/**
 * The original mod's GeckoLib keyframe animations (stare, crawl_2, swim, climb, crawl), baked into code.
 * Rotations are already converted to vanilla model space (radians), positions to model pixels.
 */
public final class ManAnimations {
	public static final class Track {
		final int bone;
		final float[] times;
		final float[][] values;

		Track(int bone, float[] times, float[][] values) {
			this.bone = bone;
			this.times = times;
			this.values = values;
		}

		float[] sample(float t) {
			int n = this.times.length;
			if (n == 1 || t <= this.times[0]) {
				return this.values[0];
			}
			if (t >= this.times[n - 1]) {
				return this.values[n - 1];
			}
			for (int i = 0; i < n - 1; i++) {
				if (t <= this.times[i + 1]) {
					float span = this.times[i + 1] - this.times[i];
					float a = span <= 0.0F ? 0.0F : (t - this.times[i]) / span;
					float[] v0 = this.values[i];
					float[] v1 = this.values[i + 1];
					return new float[]{v0[0] + (v1[0] - v0[0]) * a, v0[1] + (v1[1] - v0[1]) * a, v0[2] + (v1[2] - v0[2]) * a};
				}
			}
			return this.values[n - 1];
		}
	}

	public static final class Anim {
		final float length;
		final Track[] rotation;
		final Track[] position;
		final Track[] scale;

		Anim(float length, Track[] rotation, Track[] position, Track[] scale) {
			this.length = length;
			this.rotation = rotation;
			this.position = position;
			this.scale = scale;
		}
	}

	/** Resets every part to its base pose, then applies the animation at the given time (seconds, looping). */
	public static void apply(Anim anim, float seconds, ModelPart[] parts, float[][] base) {
		for (int i = 0; i < parts.length; i++) {
			ModelPart p = parts[i];
			p.x = base[i][0];
			p.y = base[i][1];
			p.z = base[i][2];
			p.xRot = 0.0F;
			p.yRot = 0.0F;
			p.zRot = 0.0F;
			p.xScale = 1.0F;
			p.yScale = 1.0F;
			p.zScale = 1.0F;
		}
		float t = anim.length > 0.0F ? seconds % anim.length : 0.0F;
		for (Track tr : anim.rotation) {
			float[] v = tr.sample(t);
			parts[tr.bone].xRot = v[0];
			parts[tr.bone].yRot = v[1];
			parts[tr.bone].zRot = v[2];
		}
		for (Track tr : anim.position) {
			float[] v = tr.sample(t);
			parts[tr.bone].x = base[tr.bone][0] + v[0];
			parts[tr.bone].y = base[tr.bone][1] + v[1];
			parts[tr.bone].z = base[tr.bone][2] + v[2];
		}
		for (Track tr : anim.scale) {
			float[] v = tr.sample(t);
			parts[tr.bone].xScale = v[0];
			parts[tr.bone].yScale = v[1];
			parts[tr.bone].zScale = v[2];
		}
	}

	public static final Anim STARE = new Anim(0.25F,
			new Track[]{
				new Track(0, new float[]{0F,0.25F}, new float[][]{{0F,0F,0F},{0F,0F,0F}}),
				new Track(19, new float[]{0F,0.25F}, new float[][]{{0.07676F,-0.30599F,0.22514F},{0.07676F,-0.30599F,0.22514F}}),
				new Track(20, new float[]{0F,0.25F}, new float[][]{{0.61087F,0F,0F},{0.61087F,0F,0F}}),
				new Track(21, new float[]{0F,0.25F}, new float[][]{{-0.39433F,0.31763F,-0.19965F},{-0.39433F,0.31763F,-0.19965F}}),
				new Track(22, new float[]{0F,0.25F}, new float[][]{{0.87266F,0F,0F},{0.87266F,0F,0F}}),
				new Track(7, new float[]{0F,0.25F}, new float[][]{{-0.45275F,0.11877F,-0.72696F},{-0.45275F,0.11877F,-0.72696F}}),
				new Track(8, new float[]{0F,0.25F}, new float[][]{{-0.40282F,-0.98336F,0.10796F},{-0.40282F,-0.98336F,0.10796F}}),
				new Track(9, new float[]{0F,0.25F}, new float[][]{{0F,0F,-0.17453F},{0F,0F,-0.17453F}}),
				new Track(11, new float[]{0F,0.25F}, new float[][]{{0F,0F,-0.47997F},{0F,0F,-0.47997F}}),
				new Track(10, new float[]{0F,0.25F}, new float[][]{{0F,0F,-0.21817F},{0F,0F,-0.21817F}}),
				new Track(12, new float[]{0F,0.25F}, new float[][]{{0F,0F,0.3927F},{0F,0F,0.3927F}}),
				new Track(13, new float[]{0F,0.25F}, new float[][]{{-0.98319F,-0.24977F,0.56552F},{-0.98319F,-0.24977F,0.56552F}}),
				new Track(14, new float[]{0F,0.25F}, new float[][]{{0.38891F,0.75697F,-0.79381F},{0.38891F,0.75697F,-0.79381F}}),
				new Track(16, new float[]{0F,0.25F}, new float[][]{{0F,0F,0.21817F},{0F,0F,0.21817F}}),
				new Track(17, new float[]{0F,0.25F}, new float[][]{{0F,0F,0.34907F},{0F,0F,0.34907F}}),
				new Track(18, new float[]{0F,0.25F}, new float[][]{{0F,0F,0.17453F},{0F,0F,0.17453F}}),
				new Track(15, new float[]{0F,0.25F}, new float[][]{{0F,0F,-0.21817F},{0F,0F,-0.21817F}}),
				new Track(2, new float[]{0F,0.25F}, new float[][]{{0.1309F,0F,0F},{0.1309F,0F,0F}}),
				new Track(3, new float[]{0F,0.25F}, new float[][]{{0.62872F,-0.31067F,-0.47991F},{0.62872F,-0.31067F,-0.47991F}}),
				new Track(5, new float[]{0F,0.25F}, new float[][]{{-1.87513F,-0.0187F,0.51079F},{-1.87513F,-0.0187F,0.51079F}}),
				new Track(1, new float[]{0F,0.25F}, new float[][]{{0.3927F,0F,0F},{0.3927F,0F,0F}}),
				new Track(4, new float[]{0F,0.25F}, new float[][]{{0.89988F,0.01744F,0.08967F},{0.89988F,0.01744F,0.08967F}})},
			new Track[]{
				new Track(0, new float[]{0F,0.25F}, new float[][]{{0F,2F,0F},{0F,2F,0F}}),
				new Track(3, new float[]{0F,0.25F}, new float[][]{{-1F,0F,2F},{-1F,0F,2F}}),
				new Track(6, new float[]{0F,0.25F}, new float[][]{{0F,0F,0F},{0F,0F,0F}})},
			new Track[]{
				new Track(6, new float[]{0F,0.25F}, new float[][]{{1F,1F,1F},{1F,1F,1F}})});

	public static final Anim CRAWL_2 = new Anim(1F,
			new Track[]{
				new Track(0, new float[]{0F}, new float[][]{{1.00356F,0F,0F}}),
				new Track(19, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{-0.2618F,0F,0F},{-2.39983F,0F,0F},{-0.2618F,0F,0F},{-2.39983F,0F,0F},{-0.2618F,0F,0F}}),
				new Track(20, new float[]{0F,0.125F,0.25F,0.375F,0.5F,0.625F,0.75F,0.875F,1F}, new float[][]{{0.5236F,0F,0F},{2.15984F,0F,0F},{2.13803F,0F,0F},{1.76715F,0F,0F},{0.5236F,0F,0F},{2.15984F,0F,0F},{2.13803F,0F,0F},{1.76715F,0F,0F},{0.5236F,0F,0F}}),
				new Track(21, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{-2.57436F,0F,0F},{-0.2618F,0F,0F},{-2.57436F,0F,0F},{-0.2618F,0F,0F},{-2.57436F,0F,0F}}),
				new Track(22, new float[]{0F,0.125F,0.25F,0.375F,0.5F,0.625F,0.75F,0.875F,1F}, new float[][]{{2.05076F,0F,0F},{1.8326F,0F,0F},{0.47997F,0F,0F},{2.39983F,0F,0F},{2.05076F,0F,0F},{1.8326F,0F,0F},{0.47997F,0F,0F},{2.39983F,0F,0F},{2.05076F,0F,0F}}),
				new Track(1, new float[]{0F,0.125F,0.25F,0.375F,0.5F,0.625F,0.75F,0.875F,1F}, new float[][]{{-0.08727F,0F,0F},{0.04363F,0F,0F},{-0.08727F,0F,0F},{0.04363F,0F,0F},{-0.08727F,0F,0F},{0.04363F,0F,0F},{-0.08727F,0F,0F},{0.04363F,0F,0F},{-0.08727F,0F,0F}}),
				new Track(2, new float[]{0F}, new float[][]{{0.2618F,0F,0F}}),
				new Track(3, new float[]{0F,0.125F,0.25F,0.375F,0.5F,0.625F,0.75F,0.875F,1F}, new float[][]{{-0.1309F,0F,0F},{0.1309F,0F,0F},{-0.1309F,0F,0F},{0.1309F,0F,0F},{-0.1309F,0F,0F},{0.1309F,0F,0F},{-0.1309F,0F,0F},{0.1309F,0F,0F},{-0.1309F,0F,0F}}),
				new Track(5, new float[]{0F,0.0417F,0.0833F,0.125F,0.1667F,0.2083F,0.25F,0.2917F,0.3333F,0.375F,0.4167F,0.4583F,0.5F,0.5417F,0.5833F,0.625F,0.6667F,0.7083F,0.75F,0.7917F,0.8333F,0.875F,0.9167F,0.9583F,1F}, new float[][]{{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F},{-2.31323F,0.17437F,0.00769F},{-2.2696F,-0.17437F,-0.00769F}}),
				new Track(7, new float[]{0F,0.125F,0.25F,0.5F,0.625F,0.75F,1F}, new float[][]{{-3.41128F,1.25352F,1.85392F},{-3.58347F,0.78682F,1.19445F},{-2.62119F,0.58193F,0.53497F},{-3.41128F,1.25352F,1.85392F},{-3.58347F,0.87409F,1.19445F},{-2.62119F,0.49466F,0.53497F},{-3.41128F,1.25352F,1.85392F}}),
				new Track(8, new float[]{0F,0.25F,0.3333F,0.5F,0.75F,0.8333F,1F}, new float[][]{{0.64701F,-0.35953F,1.5284F},{0.25431F,-1.19138F,0.73566F},{0.83714F,-0.59328F,1.62166F},{0.64701F,-0.35953F,1.5284F},{0.25431F,-1.19138F,0.73566F},{0.83714F,-0.59328F,1.62166F},{0.64701F,-0.35953F,1.5284F}}),
				new Track(9, new float[]{0F}, new float[][]{{0.34907F,0F,-0.82903F}}),
				new Track(11, new float[]{0F}, new float[][]{{0F,0F,-0.69813F}}),
				new Track(10, new float[]{0F}, new float[][]{{-0.2618F,0F,-0.5236F}}),
				new Track(12, new float[]{0F}, new float[][]{{0F,0F,1.65806F}}),
				new Track(13, new float[]{0F,0.1667F,0.25F,0.3333F,0.5F,0.6667F,0.75F,0.8333F,1F}, new float[][]{{-4.0735F,-1.43107F,-1.64843F},{0.53977F,-1.39745F,2.25574F},{0.75783F,-1.44009F,2.08998F},{-0.26834F,-1.41674F,1.43788F},{-4.0735F,-1.43107F,-1.64843F},{0.53977F,-1.39745F,2.25574F},{0.75783F,-1.30047F,2.08998F},{-0.26834F,-1.41674F,1.43788F},{-4.0735F,-1.43107F,-1.64843F}}),
				new Track(14, new float[]{0F,0.1667F,0.25F,0.3333F,0.5F,0.6667F,0.75F,0.8333F,1F}, new float[][]{{-0.18843F,0.49611F,-0.69816F},{0.08581F,0.47308F,-1.56215F},{0.05341F,0.47121F,-1.62587F},{-0.3693F,0.3143F,-0.47871F},{-0.18843F,0.49611F,-0.69816F},{0.08581F,0.47308F,-1.56215F},{0.05341F,0.47121F,-1.62587F},{-0.3693F,0.3143F,-0.47871F},{-0.18843F,0.49611F,-0.69816F}}),
				new Track(16, new float[]{0F}, new float[][]{{0F,0F,1.00356F}}),
				new Track(17, new float[]{0F}, new float[][]{{0F,0F,1.309F}}),
				new Track(18, new float[]{0F}, new float[][]{{0F,0F,0.87266F}}),
				new Track(15, new float[]{0F}, new float[][]{{0F,0F,-1.26536F}}),
				new Track(4, new float[]{0F}, new float[][]{{0.7854F,0F,0F}})},
			new Track[]{
				new Track(0, new float[]{0F,0.125F,0.25F,0.375F,0.5F,0.625F,0.75F,0.875F,1F}, new float[][]{{0F,0F,31F},{0F,-3F,31F},{0F,0F,31F},{0F,-3F,31F},{0F,0F,31F},{0F,-3F,31F},{0F,0F,31F},{0F,-3F,31F},{0F,0F,31F}})},
			new Track[]{
				new Track(6, new float[]{0F,0.0417F,0.0833F,0.125F,0.1667F,0.2083F,0.25F,0.2917F,0.3333F,0.375F,0.4167F,0.4583F,0.5F,0.5417F,0.5833F,0.625F,0.6667F,0.7083F,0.75F,0.7917F,0.8333F,0.875F,0.9167F,0.9583F,1F}, new float[][]{{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F},{1F,1F,1F},{1F,1.4F,1F}})});

	public static final Anim SWIM = new Anim(0.625F,
			new Track[]{
				new Track(0, new float[]{0F}, new float[][]{{-5.27923F,0F,0F}}),
				new Track(19, new float[]{0F,0.2917F,0.625F}, new float[][]{{0.74176F,0F,0F},{-0.1309F,0F,0F},{0.74176F,0F,0F}}),
				new Track(20, new float[]{0F,0.2917F,0.625F}, new float[][]{{0.17453F,0F,0F},{-0.04363F,0F,0F},{0.17453F,0F,0F}}),
				new Track(21, new float[]{0F,0.2917F,0.625F}, new float[][]{{-0.2618F,0F,0F},{0.6545F,0F,0F},{-0.2618F,0F,0F}}),
				new Track(22, new float[]{0F,0.2917F,0.625F}, new float[][]{{0.2618F,0F,0F},{0.47997F,0F,0F},{0.2618F,0F,0F}}),
				new Track(1, new float[]{0F,0.2917F,0.625F}, new float[][]{{0.17453F,0F,0F},{-0.08727F,0F,0F},{0.17453F,0F,0F}}),
				new Track(2, new float[]{0F,0.2917F,0.625F}, new float[][]{{0F,0F,0F},{-0.2618F,0F,0F},{0F,0F,0F}}),
				new Track(3, new float[]{0F,0.2917F,0.625F}, new float[][]{{-0.7854F,0F,0F},{-0.21817F,0F,0F},{-0.7854F,0F,0F}}),
				new Track(5, new float[]{0F,0.0417F,0.0833F,0.125F,0.1667F,0.2083F,0.25F,0.2917F,0.3333F,0.375F,0.4167F,0.4583F,0.5F,0.5417F,0.5833F,0.625F}, new float[][]{{-0.47646F,-0.06031F,0.11625F},{-0.47646F,0.06031F,-0.11625F},{-0.47646F,-0.06031F,0.11625F},{-0.47646F,0.06031F,-0.11625F},{-0.47646F,-0.06031F,0.11625F},{-0.47646F,0.06031F,-0.11625F},{-0.47646F,-0.06031F,0.11625F},{-0.47646F,0.06031F,-0.11625F},{-0.47646F,-0.06031F,0.11625F},{-0.47646F,0.06031F,-0.11625F},{-0.47646F,0.06031F,-0.11625F},{-0.47646F,-0.06031F,0.11625F},{-0.47646F,0.06031F,-0.11625F},{-0.47646F,-0.06031F,0.11625F},{-0.47646F,0.06031F,-0.11625F},{-0.47646F,-0.06031F,0.11625F}}),
				new Track(7, new float[]{0F,0.2917F,0.625F}, new float[][]{{-1.50786F,0.3752F,0.08914F},{-1.76966F,0.3752F,0.08914F},{-1.50786F,0.3752F,0.08914F}}),
				new Track(8, new float[]{0F,0.2917F,0.625F}, new float[][]{{0.83896F,-0.53381F,0.83889F},{-0.26999F,-0.90131F,0.17318F},{0.83896F,-0.53381F,0.83889F}}),
				new Track(13, new float[]{0F,0.2917F,0.625F}, new float[][]{{-1.78896F,-0.34907F,0F},{-0.87266F,-0.34907F,0F},{-1.78896F,-0.34907F,0F}}),
				new Track(14, new float[]{0F,0.2917F,0.625F}, new float[][]{{0F,0.9163F,-0.21817F},{0.46263F,0.82267F,-0.81563F},{0F,0.9163F,-0.21817F}})},
			new Track[]{
				new Track(0, new float[]{0F}, new float[][]{{0F,9F,26F}}),
				new Track(6, new float[]{0F,0.0417F,0.0833F,0.125F,0.1667F,0.2083F,0.25F,0.2917F,0.3333F,0.375F,0.4167F,0.4583F,0.5F,0.5417F,0.5833F,0.625F}, new float[][]{{0F,0F,0F},{0F,-2F,0F},{0F,0F,0F},{0F,-2F,0F},{0F,0F,0F},{0F,-2F,0F},{0F,0F,0F},{0F,-2F,0F},{0F,0F,0F},{0F,-2F,0F},{0F,-2F,0F},{0F,0F,0F},{0F,-2F,0F},{0F,0F,0F},{0F,-2F,0F},{0F,0F,0F}})},
			new Track[]{
				new Track(6, new float[]{0F,0.0417F,0.0833F,0.125F,0.1667F,0.2083F,0.25F,0.2917F,0.3333F,0.375F,0.4167F,0.4583F,0.5F,0.5417F,0.5833F,0.625F}, new float[][]{{1F,1F,1F},{1F,0.7F,1F},{1F,1F,1F},{1F,0.7F,1F},{1F,1F,1F},{1F,0.7F,1F},{1F,1F,1F},{1F,0.7F,1F},{1F,1F,1F},{1F,0.7F,1F},{1F,0.7F,1F},{1F,1F,1F},{1F,0.7F,1F},{1F,1F,1F},{1F,0.7F,1F},{1F,1F,1F}})});

	public static final Anim CLIMB = new Anim(0.5F,
			new Track[]{
				new Track(19, new float[]{0F,0.25F,0.375F,0.5F}, new float[][]{{-2.35703F,-0.53514F,-0.47226F},{-0.96255F,-0.68906F,-0.07362F},{-1.9748F,-1.38468F,-0.61946F},{-2.35703F,-0.53514F,-0.47226F}}),
				new Track(20, new float[]{0F,0.125F,0.25F,0.5F}, new float[][]{{1.94416F,0.31517F,-0.15262F},{1.37445F,0F,0F},{0.74176F,0F,0F},{1.94416F,0.31517F,-0.15262F}}),
				new Track(21, new float[]{0F,0.125F,0.25F,0.5F}, new float[][]{{-0.70572F,0.45511F,-0.17543F},{-2.14276F,1.34752F,0.6278F},{-1.80784F,0.63086F,-0.27793F},{-0.70572F,0.45511F,-0.17543F}}),
				new Track(22, new float[]{0F,0.125F,0.25F,0.5F}, new float[][]{{0.5236F,0F,0F},{1.39626F,0F,0F},{1.83674F,0.2148F,-0.03848F},{0.5236F,0F,0F}}),
				new Track(1, new float[]{0F,0.25F,0.5F}, new float[][]{{0F,0F,0.1309F},{0F,0F,-0.1309F},{0F,0F,0.1309F}}),
				new Track(2, new float[]{0F,0.5F}, new float[][]{{-0.2618F,0F,0F},{-0.2618F,0F,0F}}),
				new Track(3, new float[]{0F,0.5F}, new float[][]{{-0.61087F,0F,0F},{-0.61087F,0F,0F}}),
				new Track(5, new float[]{0F,0.0417F,0.0833F,0.125F,0.1667F,0.2083F,0.25F,0.2917F,0.3333F,0.375F,0.4167F,0.4583F,0.5F}, new float[][]{{-0.76171F,0.21427F,-0.21936F},{-0.77774F,-0.1231F,0.12404F},{-0.76171F,0.21427F,-0.21936F},{-0.77774F,-0.1231F,0.12404F},{-0.76171F,0.21427F,-0.21936F},{-0.77774F,-0.1231F,0.12404F},{-0.76171F,0.21427F,-0.21936F},{-0.77774F,-0.1231F,0.12404F},{-0.76171F,0.21427F,-0.21936F},{-0.77774F,-0.1231F,0.12404F},{-0.76171F,0.21427F,-0.21936F},{-0.77774F,-0.1231F,0.12404F},{-0.76171F,0.21427F,-0.21936F}}),
				new Track(7, new float[]{0F,0.125F,0.25F,0.375F,0.5F}, new float[][]{{1.28518F,0.59731F,-2.04955F},{1.97471F,0.30169F,-4.16474F},{0.70678F,1.25629F,-3.59684F},{1.22536F,0.37486F,-2.79579F},{1.28518F,0.59731F,-2.04955F}}),
				new Track(8, new float[]{0F,0.125F,0.25F,0.375F,0.5F}, new float[][]{{0F,0F,1.8326F},{0F,0F,1.7017F},{0F,0F,1.309F},{0F,0F,2.53073F},{0F,0F,1.8326F}}),
				new Track(9, new float[]{0F,0.5F}, new float[][]{{0.14763F,-0.09344F,-0.56032F},{0.14763F,-0.09344F,-0.56032F}}),
				new Track(11, new float[]{0F,0.5F}, new float[][]{{0F,0F,-0.6545F},{0F,0F,-0.6545F}}),
				new Track(10, new float[]{0F,0.5F}, new float[][]{{-0.18969F,0.10843F,-0.68781F},{-0.18969F,0.10843F,-0.68781F}}),
				new Track(12, new float[]{0F,0.5F}, new float[][]{{-1.45945F,0.0306F,0.00291F},{-1.45945F,0.0306F,0.00291F}}),
				new Track(13, new float[]{0F,0.125F,0.25F,0.375F,0.5F}, new float[][]{{-5.92851F,-0.99461F,-3.21831F},{-5.16337F,-0.38651F,-3.29767F},{-4.85369F,-0.75006F,-4.12253F},{-4.97663F,-0.00854F,-3.19105F},{-5.92851F,-0.99461F,-3.21831F}}),
				new Track(14, new float[]{0F,0.125F,0.25F,0.375F,0.5F}, new float[][]{{-0.56198F,-0.02404F,-1.23596F},{-0.12066F,0.18968F,-2.5534F},{0.11648F,-0.03087F,-1.63104F},{-0.69053F,0.12871F,-1.6375F},{-0.56198F,-0.02404F,-1.23596F}}),
				new Track(16, new float[]{0F,0.5F}, new float[][]{{0.12979F,-0.01704F,0.35017F},{0.12979F,-0.01704F,0.35017F}}),
				new Track(17, new float[]{0F,0.5F}, new float[][]{{0F,0F,0.30543F},{0F,0F,0.30543F}}),
				new Track(18, new float[]{0F,0.5F}, new float[][]{{-0.08727F,0F,0.17453F},{-0.08727F,0F,0.17453F}}),
				new Track(15, new float[]{0F,0.5F}, new float[][]{{-1.9759F,-0.24146F,-2.10931F},{-1.9759F,-0.24146F,-2.10931F}})},
			new Track[]{
				},
			new Track[]{
				});

	public static final Anim CRAWL = new Anim(1F,
			new Track[]{
				new Track(0, new float[]{0F,0.5F,1F}, new float[][]{{1.5708F,0F,0F},{1.5708F,0F,0F},{1.5708F,0F,0F}}),
				new Track(19, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{-0.34088F,-0.04928F,0.01264F},{-0.23375F,-0.25513F,0.68914F},{-0.34088F,-0.04928F,0.01264F},{-0.23375F,-0.25513F,0.68914F},{-0.34088F,-0.04928F,0.01264F}}),
				new Track(20, new float[]{0F,0.125F,0.25F,0.5F,0.625F,0.75F,1F}, new float[][]{{0.21817F,0F,0F},{0.59871F,-0.10866F,-0.74071F},{0.01932F,-0.21732F,-1.48142F},{0.21817F,0F,0F},{0.59871F,-0.10866F,-0.74071F},{0.01932F,-0.21732F,-1.48142F},{0.21817F,0F,0F}}),
				new Track(21, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{-0.27683F,0.16657F,-0.61267F},{-0.32038F,-0.03254F,0.01331F},{-0.27683F,0.16657F,-0.61267F},{-0.32038F,-0.03254F,0.01331F},{-0.27683F,0.16657F,-0.61267F}}),
				new Track(22, new float[]{0F,0.25F,0.375F,0.5F,0.75F,0.875F,1F}, new float[][]{{0F,0F,1.35263F},{0.17453F,0F,0F},{0.5236F,0F,0.67632F},{0F,0F,1.35263F},{0.17453F,0F,0F},{0.43633F,0F,0.67632F},{0F,0F,1.35263F}}),
				new Track(1, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{-0.1309F,0F,0F},{0F,0F,0F},{-0.1309F,0F,0F},{0F,0F,0F},{-0.1309F,0F,0F}}),
				new Track(2, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{0F,0F,-0.08727F},{0F,0F,0.04363F},{0F,0F,-0.04363F},{0F,0F,0.08727F},{0F,0F,-0.08727F}}),
				new Track(3, new float[]{0F,0.5F,1F}, new float[][]{{-1.22173F,0F,0F},{-1.22173F,0F,0F},{-1.22173F,0F,0F}}),
				new Track(5, new float[]{0F,0.0417F,0.0833F,0.125F,0.1667F,0.2083F,0.25F,0.2917F,0.3333F,0.375F,0.4167F,0.4583F,0.5F,0.5417F,0.5833F,0.625F,0.6667F,0.7083F,0.75F,0.7917F,0.8333F,0.875F,0.9167F,0.9583F,1F}, new float[][]{{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F},{-0.68872F,0.121F,-0.1456F},{-0.6906F,-0.11185F,0.13426F}}),
				new Track(7, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{-4.53427F,0.3923F,-4.51229F},{-4.01378F,1.5091F,-5.27914F},{-4.53427F,0.3923F,-4.51229F},{-4.01378F,1.5091F,-5.27914F},{-4.53427F,0.3923F,-4.51229F}}),
				new Track(8, new float[]{0F,0.125F,0.25F,0.5F,0.625F,0.75F,1F}, new float[][]{{0F,0F,2.13803F},{0F,0F,0.85085F},{0F,0F,0.43633F},{0F,0F,2.13803F},{0F,0F,0.85085F},{0F,0F,0.43633F},{0F,0F,2.13803F}}),
				new Track(9, new float[]{0F,0.5F,1F}, new float[][]{{0.1642F,-0.05943F,-0.34417F},{0.1642F,-0.05943F,-0.34417F},{0.1642F,-0.05943F,-0.34417F}}),
				new Track(11, new float[]{0F,0.5F,1F}, new float[][]{{0F,0F,-0.47997F},{0F,0F,-0.47997F},{0F,0F,-0.47997F}}),
				new Track(10, new float[]{0F,0.5F,1F}, new float[][]{{-0.16035F,0.06256F,-0.29078F},{-0.16035F,0.06256F,-0.29078F},{-0.16035F,0.06256F,-0.29078F}}),
				new Track(12, new float[]{0F,0.5F,1F}, new float[][]{{-1.1781F,0F,0F},{-1.1781F,0F,0F},{-1.1781F,0F,0F}}),
				new Track(13, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{-5.1161F,-1.32016F,-2.16009F},{-4.6865F,-0.37774F,-1.80658F},{-5.1161F,-1.32016F,-2.16009F},{-4.6865F,-0.37774F,-1.80658F},{-5.1161F,-1.32016F,-2.16009F}}),
				new Track(14, new float[]{0F,0.25F,0.375F,0.5F,0.75F,0.875F,1F}, new float[][]{{0F,0F,-0.69813F},{0F,0F,-2.22529F},{0F,0F,-1.11265F},{0F,0F,-0.69813F},{0F,0F,-2.22529F},{0F,0F,-1.11265F},{0F,0F,-0.69813F}}),
				new Track(16, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{0.21095F,0.05605F,0.25586F},{0.19417F,0.10011F,0.47021F},{0.21095F,0.05605F,0.25586F},{0.19417F,0.10011F,0.47021F},{0.21095F,0.05605F,0.25586F}}),
				new Track(17, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{0F,0F,0.21817F},{0F,0F,0.5236F},{0F,0F,0.21817F},{0F,0F,0.5236F},{0F,0F,0.21817F}}),
				new Track(18, new float[]{0F,0.25F,0.5F,0.75F,1F}, new float[][]{{-0.33954F,-0.10494F,0.25572F},{-0.32381F,-0.14762F,0.38047F},{-0.33954F,-0.10494F,0.25572F},{-0.32381F,-0.14762F,0.38047F},{-0.33954F,-0.10494F,0.25572F}}),
				new Track(15, new float[]{0F,0.5F,1F}, new float[][]{{-1.39626F,0F,-2.18166F},{-1.39626F,0F,-2.18166F},{-1.39626F,0F,-2.18166F}})},
			new Track[]{
				new Track(0, new float[]{0F,0.5F,1F}, new float[][]{{0F,-5F,29F},{0F,-5F,29F},{0F,-5F,29F}})},
			new Track[]{
				});

	private ManAnimations() {}
}

package dev.azio.man;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ManSounds {
	public static final SoundEvent SPAWN_1 = reg("spawn_1");
	public static final SoundEvent SPAWN_2 = reg("spawn_2");
	public static final SoundEvent SPAWN_3 = reg("spawn_3");
	public static final SoundEvent SPAWN_4 = reg("spawn_4");
	public static final SoundEvent SPAWN_5 = reg("spawn_5");
	public static final SoundEvent VANISH = reg("vanish");
	public static final SoundEvent LOOK = reg("look");
	public static final SoundEvent JUMPSCARE = reg("jumpscare");
	public static final SoundEvent LOOP = reg("loop");
	public static final SoundEvent WHISPER_1 = reg("short_whisper_1");
	public static final SoundEvent WHISPER_2 = reg("short_whisper_2");

	public static final SoundEvent[] SPAWN = {SPAWN_1, SPAWN_2, SPAWN_3, SPAWN_4, SPAWN_5};
	public static final SoundEvent[] WHISPER = {WHISPER_1, WHISPER_2};

	private static SoundEvent reg(String name) {
		Identifier id = Identifier.fromNamespaceAndPath(ManMod.MODID, name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void init() {
		// touching this class registers the sounds
	}

	private ManSounds() {}
}

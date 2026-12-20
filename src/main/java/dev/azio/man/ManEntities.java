package dev.azio.man;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ManEntities {
	public static final EntityType<StalkerManEntity> STALKER = register("manfromthefog",
			EntityType.Builder.<StalkerManEntity>of(StalkerManEntity::new, MobCategory.MONSTER)
					.sized(0.6F, 3.0F).clientTrackingRange(64).updateInterval(3));

	public static final EntityType<AggressiveManEntity> AGGRESSIVE = register("managgresive",
			EntityType.Builder.<AggressiveManEntity>of(AggressiveManEntity::new, MobCategory.MONSTER)
					.sized(0.6F, 3.0F).clientTrackingRange(200).updateInterval(3));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE,
				Identifier.fromNamespaceAndPath(ManMod.MODID, name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(STALKER, StalkerManEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(AGGRESSIVE, AggressiveManEntity.createAttributes());
	}

	private ManEntities() {}
}

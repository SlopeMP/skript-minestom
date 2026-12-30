package ch.njol.skript.util;

import net.kyori.adventure.key.Key;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.registry.DynamicRegistry;
import net.minestom.server.registry.RegistryKey;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Wrapper around a Minestom {@link RegistryKey}{@code <}{@link DamageType}{@code >} for Skript's
 * {@code damagecause} type, supporting both vanilla damage type keys and upstream Skript aliases.
 */
public final class DamageCause {

	private static final Map<String, RegistryKey<DamageType>> ALIASES = Map.ofEntries(
		Map.entry("void", DamageType.OUT_OF_WORLD),
		Map.entry("drowning", DamageType.DROWN),
		Map.entry("fire", DamageType.IN_FIRE),
		Map.entry("burning", DamageType.ON_FIRE),
		Map.entry("fire_tick", DamageType.ON_FIRE),
		Map.entry("suffocation", DamageType.IN_WALL),
		Map.entry("suffocating", DamageType.IN_WALL),
		Map.entry("starvation", DamageType.STARVE),
		Map.entry("starving", DamageType.STARVE),
		Map.entry("falling", DamageType.FALL),
		Map.entry("lightning", DamageType.LIGHTNING_BOLT),
		Map.entry("attack", DamageType.PLAYER_ATTACK),
		Map.entry("entity_attack", DamageType.MOB_ATTACK),
		Map.entry("projectile", DamageType.ARROW),
		Map.entry("magma", DamageType.HOT_FLOOR),
		Map.entry("potion", DamageType.MAGIC),
		Map.entry("poison", DamageType.MAGIC),
		Map.entry("block_explosion", DamageType.EXPLOSION),
		Map.entry("entity_explosion", DamageType.PLAYER_EXPLOSION),
		Map.entry("contact", DamageType.CACTUS),
		Map.entry("freezing", DamageType.FREEZE),
		Map.entry("dryout", DamageType.DRY_OUT),
		Map.entry("world_border", DamageType.OUTSIDE_BORDER),
		Map.entry("border", DamageType.OUTSIDE_BORDER),
		Map.entry("kill", DamageType.GENERIC_KILL),
		Map.entry("suicide", DamageType.GENERIC_KILL),
		Map.entry("custom", DamageType.GENERIC),
		Map.entry("unknown", DamageType.GENERIC),
		Map.entry("melting", DamageType.ON_FIRE),
		Map.entry("berry_bush", DamageType.SWEET_BERRY_BUSH),
		Map.entry("sweet_berries", DamageType.SWEET_BERRY_BUSH),
		Map.entry("elytra", DamageType.FLY_INTO_WALL),
		Map.entry("kinetic", DamageType.FLY_INTO_WALL),
		Map.entry("anvil", DamageType.FALLING_ANVIL),
		Map.entry("stalactite", DamageType.FALLING_STALACTITE)
	);

	private final RegistryKey<DamageType> key;

	public DamageCause(RegistryKey<DamageType> key) {
		this.key = Objects.requireNonNull(key, "key");
	}

	public static DamageCause of(RegistryKey<DamageType> key) {
		return new DamageCause(key);
	}

	public RegistryKey<DamageType> getKey() {
		return key;
	}

	public String getName() {
		Key k = key.key();
		if ("minecraft".equals(k.namespace())) {
			return k.value().replace('_', ' ');
		}
		return k.asString().replace('_', ' ');
	}

	public static @Nullable DamageCause parse(String input) {
		String normalized = input.toLowerCase(Locale.ENGLISH).trim();
		if (normalized.isEmpty()) return null;
		normalized = normalized.replace('-', '_').replace(' ', '_');
		if (normalized.endsWith("_damage")) {
			normalized = normalized.substring(0, normalized.length() - "_damage".length());
		}

		RegistryKey<DamageType> aliased = ALIASES.get(normalized);
		if (aliased != null) {
			return new DamageCause(aliased);
		}

		String namespaced = normalized.contains(":") ? normalized : "minecraft:" + normalized;
		if (!Key.parseable(namespaced)) return null;

		DynamicRegistry<DamageType> registry = MinecraftServer.getDamageTypeRegistry();
		if (registry != null) {
			RegistryKey<DamageType> resolved = registry.getKey(Key.key(namespaced));
			if (resolved != null) return new DamageCause(resolved);
		}
		return null;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof DamageCause other)) return false;
		return key.equals(other.key);
	}

	@Override
	public int hashCode() {
		return key.hashCode();
	}

	@Override
	public String toString() {
		return getName();
	}

}

package com.github.hapily04.skriptminestom.util;

import net.minestom.server.entity.Player;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.play.SetCooldownPacket;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks per-player item cooldowns and sends {@link SetCooldownPacket} to clients.
 */
public final class ItemCooldownTracker {

	private static final Map<UUID, Map<String, Long>> COOLDOWNS = new ConcurrentHashMap<>();

	private ItemCooldownTracker() {}

	public static void setCooldown(Player player, Material material, int ticks) {
		String group = material.key().asString();
		int clamped = Math.max(0, ticks);
		player.sendPacket(new SetCooldownPacket(group, clamped));
		Map<String, Long> map = COOLDOWNS.computeIfAbsent(player.getUuid(), _ -> new ConcurrentHashMap<>());
		if (clamped == 0) {
			map.remove(group);
		} else {
			map.put(group, System.currentTimeMillis() + clamped * 50L);
		}
	}

	public static long getRemainingMillis(Player player, Material material) {
		Map<String, Long> map = COOLDOWNS.get(player.getUuid());
		if (map == null) return 0L;
		String group = material.key().asString();
		Long until = map.get(group);
		if (until == null) return 0L;
		long remaining = until - System.currentTimeMillis();
		if (remaining <= 0L) {
			map.remove(group);
			return 0L;
		}
		return remaining;
	}

	public static boolean hasCooldown(Player player, Material material) {
		return getRemainingMillis(player, material) > 0L;
	}

	public static void clearPlayer(UUID uuid) {
		COOLDOWNS.remove(uuid);
	}

}

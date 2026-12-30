package com.github.hapily04.skriptminestom.util;

import net.minestom.server.event.Event;
import net.minestom.server.event.EventNode;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerPluginMessageEvent;
import net.minestom.server.event.server.ServerTickMonitorEvent;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks server tick duration (MSPT/TPS) and per-player client brand strings.
 */
public final class ServerMetricsTracker {

	private static final int WINDOW = 20;
	private static final double[] TICK_TIMES = new double[WINDOW];
	private static int index = 0;
	private static int count = 0;
	private static final Map<UUID, String> CLIENT_BRANDS = new ConcurrentHashMap<>();

	private ServerMetricsTracker() {}

	public static void listen(EventNode<Event> node) {
		node.addListener(ServerTickMonitorEvent.class, event -> {
			double ms = event.getTickMonitor().getTickTime();
			synchronized (TICK_TIMES) {
				TICK_TIMES[index] = ms;
				index = (index + 1) % WINDOW;
				if (count < WINDOW) count++;
			}
		});
		node.addListener(PlayerPluginMessageEvent.class, event -> {
			String channel = event.getIdentifier();
			if ("minecraft:brand".equals(channel) || "MC|Brand".equals(channel)) {
				String brand = decodeBrand(event.getMessage());
				if (brand != null && !brand.isEmpty()) {
					CLIENT_BRANDS.put(event.getPlayer().getUuid(), brand);
				}
			}
		});
		node.addListener(PlayerDisconnectEvent.class, event -> {
			UUID uuid = event.getPlayer().getUuid();
			CLIENT_BRANDS.remove(uuid);
			ItemCooldownTracker.clearPlayer(uuid);
		});
	}

	public static double getMspt() {
		synchronized (TICK_TIMES) {
			if (count == 0) return 0.0;
			double sum = 0.0;
			for (int i = 0; i < count; i++) sum += TICK_TIMES[i];
			return sum / count;
		}
	}

	public static double getTps() {
		double mspt = getMspt();
		if (mspt <= 50.0) return 20.0;
		return Math.min(20.0, 1000.0 / mspt);
	}

	public static @Nullable String getClientBrand(UUID uuid) {
		return CLIENT_BRANDS.get(uuid);
	}

	public static void setClientBrand(UUID uuid, String brand) {
		CLIENT_BRANDS.put(uuid, brand);
	}

	private static @Nullable String decodeBrand(byte[] data) {
		if (data == null || data.length == 0) return null;
		// Standard MC plugin message brand is a VarInt-prefixed UTF-8 string
		int pos = 0;
		int len = 0;
		int shift = 0;
		while (pos < data.length && shift < 35) {
			int b = data[pos++] & 0xFF;
			len |= (b & 0x7F) << shift;
			if ((b & 0x80) == 0) break;
			shift += 7;
		}
		if (len > 0 && pos + len <= data.length) {
			return new String(data, pos, len, StandardCharsets.UTF_8);
		}
		return new String(data, StandardCharsets.UTF_8);
	}

}

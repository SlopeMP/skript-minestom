package com.github.hapily04.skriptminestom.ban;

import com.google.gson.*;
import net.kyori.adventure.text.Component;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Paper/vanilla-compatible ban list manager backed by {@code banned-players.json}
 * and {@code banned-ips.json} in the host server root directory.
 */
public final class BanManager {

	public static final String DEFAULT_REASON = "Banned by an operator.";
	public static final String DEFAULT_SOURCE = "Skript";
	private static final String FOREVER = "forever";
	private static final DateTimeFormatter PAPER_DATE_FORMAT =
		DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z", Locale.ROOT);
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	public record PlayerBanEntry(
		@Nullable UUID uuid,
		String name,
		Instant created,
		String source,
		@Nullable Instant expires,
		String reason
	) {
		public boolean isExpired(Instant now) {
			return expires != null && !now.isBefore(expires);
		}
	}

	public record IpBanEntry(
		String ip,
		Instant created,
		String source,
		@Nullable Instant expires,
		String reason
	) {
		public boolean isExpired(Instant now) {
			return expires != null && !now.isBefore(expires);
		}
	}

	private static final Object LOCK = new Object();
	private static @Nullable Path serverRoot;
	private static final List<PlayerBanEntry> PLAYER_BANS = new ArrayList<>();
	private static final List<IpBanEntry> IP_BANS = new ArrayList<>();

	private BanManager() {}

	public static void init(Path root) {
		synchronized (LOCK) {
			serverRoot = root;
			PLAYER_BANS.clear();
			IP_BANS.clear();
			loadPlayerBansLocked();
			loadIpBansLocked();
		}
	}

	public static @Nullable Path getBannedPlayersFile() {
		synchronized (LOCK) {
			return serverRoot == null ? null : serverRoot.resolve("banned-players.json");
		}
	}

	public static @Nullable Path getBannedIpsFile() {
		synchronized (LOCK) {
			return serverRoot == null ? null : serverRoot.resolve("banned-ips.json");
		}
	}

	public static String extractIp(Player player) {
		SocketAddress address = player.getPlayerConnection().getRemoteAddress();
		if (address instanceof InetSocketAddress inet) {
			if (inet.getAddress() != null) {
				return inet.getAddress().getHostAddress();
			}
			return inet.getHostString();
		}
		String raw = address.toString();
		if (raw.startsWith("/")) raw = raw.substring(1);
		if (raw.startsWith("[")) {
			int end = raw.indexOf(']');
			if (end > 1) return raw.substring(1, end);
		}
		int colon = raw.lastIndexOf(':');
		return colon > 0 && raw.indexOf(':') == colon ? raw.substring(0, colon) : raw;
	}

	public static void banPlayer(Player player, @Nullable String reason, @Nullable Instant expires, @Nullable String source) {
		banPlayer(player.getUuid(), player.getUsername(), reason, expires, source);
		player.kick(buildKickMessage(reason, expires, false));
	}

	public static void banPlayer(@Nullable UUID uuid, String name, @Nullable String reason, @Nullable Instant expires, @Nullable String source) {
		String finalReason = reason == null || reason.isBlank() ? DEFAULT_REASON : reason;
		String finalSource = source == null || source.isBlank() ? DEFAULT_SOURCE : source;
		Instant now = Instant.now();
		PlayerBanEntry entry = new PlayerBanEntry(uuid, name, now, finalSource, expires, finalReason);
		synchronized (LOCK) {
			pruneExpiredLocked(now);
			PLAYER_BANS.removeIf(e -> matchesPlayer(e, uuid, name));
			PLAYER_BANS.add(entry);
			savePlayerBansLocked();
		}
		// Kick matching online player if connected
		for (Player online : MinecraftServer.getConnectionManager().getOnlinePlayers()) {
			if ((uuid != null && uuid.equals(online.getUuid()))
				|| (!name.isEmpty() && name.equalsIgnoreCase(online.getUsername()))) {
				online.kick(buildKickMessage(finalReason, expires, false));
			}
		}
	}

	public static void banPlayerTarget(String target, @Nullable String reason, @Nullable Instant expires, @Nullable String source) {
		UUID parsedUuid = tryParseUuid(target);
		Player online = parsedUuid != null
			? MinecraftServer.getConnectionManager().getOnlinePlayerByUuid(parsedUuid)
			: MinecraftServer.getConnectionManager().getOnlinePlayerByUsername(target);
		if (online != null) {
			banPlayer(online, reason, expires, source);
			return;
		}
		UUID uuid = parsedUuid != null ? parsedUuid : UUID.nameUUIDFromBytes(("OfflinePlayer:" + target).getBytes(StandardCharsets.UTF_8));
		String name = parsedUuid != null ? target : target;
		banPlayer(uuid, name, reason, expires, source);
	}

	public static boolean unbanPlayer(Player player) {
		return unbanPlayer(player.getUuid(), player.getUsername());
	}

	public static boolean unbanPlayer(@Nullable UUID uuid, @Nullable String name) {
		synchronized (LOCK) {
			boolean removed = PLAYER_BANS.removeIf(e -> matchesPlayer(e, uuid, name));
			if (removed) savePlayerBansLocked();
			return removed;
		}
	}

	public static boolean unbanPlayerTarget(String target) {
		UUID uuid = tryParseUuid(target);
		return unbanPlayer(uuid, target);
	}

	public static void banIp(String ip, @Nullable String reason, @Nullable Instant expires, @Nullable String source) {
		String normalized = normalizeIp(ip);
		if (normalized.isEmpty()) return;
		String finalReason = reason == null || reason.isBlank() ? DEFAULT_REASON : reason;
		String finalSource = source == null || source.isBlank() ? DEFAULT_SOURCE : source;
		Instant now = Instant.now();
		IpBanEntry entry = new IpBanEntry(normalized, now, finalSource, expires, finalReason);
		synchronized (LOCK) {
			pruneExpiredLocked(now);
			IP_BANS.removeIf(e -> e.ip().equalsIgnoreCase(normalized));
			IP_BANS.add(entry);
			saveIpBansLocked();
		}
		for (Player online : MinecraftServer.getConnectionManager().getOnlinePlayers()) {
			if (extractIp(online).equalsIgnoreCase(normalized)) {
				online.kick(buildKickMessage(finalReason, expires, true));
			}
		}
	}

	public static boolean unbanIp(String ip) {
		String normalized = normalizeIp(ip);
		synchronized (LOCK) {
			boolean removed = IP_BANS.removeIf(e -> e.ip().equalsIgnoreCase(normalized));
			if (removed) saveIpBansLocked();
			return removed;
		}
	}

	public static @Nullable PlayerBanEntry getPlayerBan(@Nullable UUID uuid, @Nullable String name) {
		Instant now = Instant.now();
		synchronized (LOCK) {
			if (pruneExpiredLocked(now)) saveAllLocked();
			for (PlayerBanEntry entry : PLAYER_BANS) {
				if (matchesPlayer(entry, uuid, name)) return entry;
			}
			return null;
		}
	}

	public static @Nullable PlayerBanEntry getPlayerBanTarget(String target) {
		UUID uuid = tryParseUuid(target);
		return getPlayerBan(uuid, target);
	}

	public static @Nullable IpBanEntry getIpBan(String ip) {
		String normalized = normalizeIp(ip);
		Instant now = Instant.now();
		synchronized (LOCK) {
			if (pruneExpiredLocked(now)) saveAllLocked();
			for (IpBanEntry entry : IP_BANS) {
				if (entry.ip().equalsIgnoreCase(normalized)) return entry;
			}
			return null;
		}
	}

	/**
	 * Checks whether a connecting player is banned by UUID/name or by IP.
	 * Returns the formatted kick message if banned, or {@code null} if allowed.
	 */
	public static @Nullable Component checkConnectionBan(Player player) {
		PlayerBanEntry playerBan = getPlayerBan(player.getUuid(), player.getUsername());
		if (playerBan != null) {
			return buildKickMessage(playerBan.reason(), playerBan.expires(), false);
		}
		IpBanEntry ipBan = getIpBan(extractIp(player));
		if (ipBan != null) {
			return buildKickMessage(ipBan.reason(), ipBan.expires(), true);
		}
		return null;
	}

	public static List<PlayerBanEntry> getPlayerBans() {
		Instant now = Instant.now();
		synchronized (LOCK) {
			if (pruneExpiredLocked(now)) saveAllLocked();
			return List.copyOf(PLAYER_BANS);
		}
	}

	public static List<IpBanEntry> getIpBans() {
		Instant now = Instant.now();
		synchronized (LOCK) {
			if (pruneExpiredLocked(now)) saveAllLocked();
			return List.copyOf(IP_BANS);
		}
	}

	private static boolean matchesPlayer(PlayerBanEntry entry, @Nullable UUID uuid, @Nullable String name) {
		if (uuid != null && entry.uuid() != null && uuid.equals(entry.uuid())) return true;
		return name != null && !name.isEmpty() && entry.name().equalsIgnoreCase(name);
	}

	private static boolean pruneExpiredLocked(Instant now) {
		boolean changed = PLAYER_BANS.removeIf(e -> e.isExpired(now));
		changed |= IP_BANS.removeIf(e -> e.isExpired(now));
		return changed;
	}

	private static Component buildKickMessage(@Nullable String reason, @Nullable Instant expires, boolean ipBan) {
		String header = ipBan ? "Your IP address is banned from this server." : "You are banned from this server.";
		String text = header + "\nReason: " + (reason == null || reason.isBlank() ? DEFAULT_REASON : reason);
		if (expires != null) {
			text += "\nExpires: " + formatInstant(expires);
		}
		return Component.text(text);
	}

	private static void loadPlayerBansLocked() {
		if (serverRoot == null) return;
		Path file = serverRoot.resolve("banned-players.json");
		if (!Files.exists(file)) return;
		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			JsonElement root = JsonParser.parseReader(reader);
			if (!root.isJsonArray()) return;
			Instant now = Instant.now();
			for (JsonElement el : root.getAsJsonArray()) {
				if (!el.isJsonObject()) continue;
				JsonObject obj = el.getAsJsonObject();
				UUID uuid = tryParseUuid(getString(obj, "uuid"));
				String name = getString(obj, "name");
				if (name == null && uuid == null) continue;
				Instant created = parseInstant(getString(obj, "created"), now);
				String source = orDefault(getString(obj, "source"), DEFAULT_SOURCE);
				Instant expires = parseExpires(getString(obj, "expires"));
				String reason = orDefault(getString(obj, "reason"), DEFAULT_REASON);
				PlayerBanEntry entry = new PlayerBanEntry(uuid, name != null ? name : uuid.toString(), created, source, expires, reason);
				if (!entry.isExpired(now)) {
					PLAYER_BANS.add(entry);
				}
			}
		} catch (IOException | JsonParseException ignored) {
		}
	}

	private static void loadIpBansLocked() {
		if (serverRoot == null) return;
		Path file = serverRoot.resolve("banned-ips.json");
		if (!Files.exists(file)) return;
		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			JsonElement root = JsonParser.parseReader(reader);
			if (!root.isJsonArray()) return;
			Instant now = Instant.now();
			for (JsonElement el : root.getAsJsonArray()) {
				if (!el.isJsonObject()) continue;
				JsonObject obj = el.getAsJsonObject();
				String ip = getString(obj, "ip");
				if (ip == null || ip.isBlank()) continue;
				Instant created = parseInstant(getString(obj, "created"), now);
				String source = orDefault(getString(obj, "source"), DEFAULT_SOURCE);
				Instant expires = parseExpires(getString(obj, "expires"));
				String reason = orDefault(getString(obj, "reason"), DEFAULT_REASON);
				IpBanEntry entry = new IpBanEntry(normalizeIp(ip), created, source, expires, reason);
				if (!entry.isExpired(now)) {
					IP_BANS.add(entry);
				}
			}
		} catch (IOException | JsonParseException ignored) {
		}
	}

	private static void saveAllLocked() {
		savePlayerBansLocked();
		saveIpBansLocked();
	}

	private static void savePlayerBansLocked() {
		if (serverRoot == null) return;
		JsonArray array = new JsonArray();
		for (PlayerBanEntry entry : PLAYER_BANS) {
			JsonObject obj = new JsonObject();
			if (entry.uuid() != null) obj.addProperty("uuid", entry.uuid().toString());
			obj.addProperty("name", entry.name());
			obj.addProperty("created", formatInstant(entry.created()));
			obj.addProperty("source", entry.source());
			obj.addProperty("expires", entry.expires() == null ? FOREVER : formatInstant(entry.expires()));
			obj.addProperty("reason", entry.reason());
			array.add(obj);
		}
		writeJson(serverRoot.resolve("banned-players.json"), array);
	}

	private static void saveIpBansLocked() {
		if (serverRoot == null) return;
		JsonArray array = new JsonArray();
		for (IpBanEntry entry : IP_BANS) {
			JsonObject obj = new JsonObject();
			obj.addProperty("ip", entry.ip());
			obj.addProperty("created", formatInstant(entry.created()));
			obj.addProperty("source", entry.source());
			obj.addProperty("expires", entry.expires() == null ? FOREVER : formatInstant(entry.expires()));
			obj.addProperty("reason", entry.reason());
			array.add(obj);
		}
		writeJson(serverRoot.resolve("banned-ips.json"), array);
	}

	private static void writeJson(Path file, JsonArray array) {
		try {
			if (file.getParent() != null) Files.createDirectories(file.getParent());
			try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
				GSON.toJson(array, writer);
			}
		} catch (IOException ignored) {
		}
	}

	private static String formatInstant(Instant instant) {
		return PAPER_DATE_FORMAT.format(ZonedDateTime.ofInstant(instant, ZoneId.systemDefault()));
	}

	private static Instant parseInstant(@Nullable String raw, Instant fallback) {
		if (raw == null || raw.isBlank()) return fallback;
		try {
			return ZonedDateTime.parse(raw, PAPER_DATE_FORMAT).toInstant();
		} catch (DateTimeParseException ignored) {
			return fallback;
		}
	}

	private static @Nullable Instant parseExpires(@Nullable String raw) {
		if (raw == null || raw.isBlank() || FOREVER.equalsIgnoreCase(raw)) return null;
		try {
			return ZonedDateTime.parse(raw, PAPER_DATE_FORMAT).toInstant();
		} catch (DateTimeParseException ignored) {
			return null;
		}
	}

	private static @Nullable String getString(JsonObject obj, String key) {
		JsonElement el = obj.get(key);
		return el != null && el.isJsonPrimitive() ? el.getAsString() : null;
	}

	private static String orDefault(@Nullable String val, String def) {
		return val == null || val.isBlank() ? def : val;
	}

	private static String normalizeIp(String ip) {
		String s = ip.trim();
		if (s.startsWith("/")) s = s.substring(1);
		return s;
	}

	private static @Nullable UUID tryParseUuid(@Nullable String value) {
		if (value == null || value.length() != 36) return null;
		try {
			return UUID.fromString(value);
		} catch (IllegalArgumentException ignored) {
			return null;
		}
	}

}

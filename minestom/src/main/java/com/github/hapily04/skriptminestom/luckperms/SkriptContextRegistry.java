package com.github.hapily04.skriptminestom.luckperms;

import ch.njol.skript.registrations.EventValues;
import com.github.hapily04.skriptminestom.SkriptMinestom;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.context.Context;
import net.luckperms.api.context.ContextCalculator;
import net.luckperms.api.context.ContextConsumer;
import net.luckperms.api.context.ContextSet;
import net.luckperms.api.context.ImmutableContextSet;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class SkriptContextRegistry {

	private static final Map<String, ContextCalculator<Player>> REGISTERED = new ConcurrentHashMap<>();

	static {
		EventValues.registerEventValue(LuckPermsContextEvent.class, Player.class, LuckPermsContextEvent::getPlayer);
	}

	public static void init() {
		// Triggers static initialization of event values during Skript registration.
	}

	private SkriptContextRegistry() {}

	public static @Nullable ContextCalculator<Player> register(
		@NotNull String rawKey,
		@NotNull Collection<String> potentialValues,
		@NotNull Function<Player, List<String>> evaluator
	) {
		LuckPerms luckPerms = SkriptMinestom.getLuckPerms();
		if (luckPerms == null) return null;

		String key = rawKey.trim().toLowerCase(Locale.ROOT);
		if (!Context.isValidKey(key)) return null;

		List<String> validPotentials = potentialValues.stream()
			.filter(v -> v != null && Context.isValidValue(v.trim()))
			.map(String::trim)
			.toList();

		ContextCalculator<Player> calculator = new ContextCalculator<>() {
			@Override
			public void calculate(@NonNull Player target, @NonNull ContextConsumer consumer) {
				List<String> values = evaluator.apply(target);
				if (values == null) return;
				for (String value : values) {
					if (value == null) continue;
					String trimmed = value.trim();
					if (Context.isValidValue(trimmed)) {
						consumer.accept(key, trimmed);
					}
				}
			}

			@Override
			public @NonNull ContextSet estimatePotentialContexts() {
				ImmutableContextSet.Builder builder = ImmutableContextSet.builder();
				for (String value : validPotentials) {
					builder.add(key, value);
				}
				return builder.build();
			}
		};

		ContextCalculator<Player> previous = REGISTERED.put(key, calculator);
		if (previous != null) {
			luckPerms.getContextManager().unregisterCalculator(previous);
		}
		luckPerms.getContextManager().registerCalculator(calculator);
		refreshOnlinePlayers(luckPerms);
		return calculator;
	}

	public static void unregister(@NotNull String rawKey, @Nullable ContextCalculator<Player> calculator) {
		if (calculator == null) return;
		LuckPerms luckPerms = SkriptMinestom.getLuckPerms();
		if (luckPerms == null) return;

		String key = rawKey.trim().toLowerCase(Locale.ROOT);
		REGISTERED.remove(key, calculator);
		luckPerms.getContextManager().unregisterCalculator(calculator);
		refreshOnlinePlayers(luckPerms);
	}

	private static void refreshOnlinePlayers(@NotNull LuckPerms luckPerms) {
		var contextManager = luckPerms.getContextManager();
		for (Player player : MinecraftServer.getConnectionManager().getOnlinePlayers()) {
			contextManager.signalContextUpdate(player);
		}
	}

	public static final class LuckPermsContextEvent extends Event {

		private final Player player;
		private List<String> returnValues = List.of();

		public LuckPermsContextEvent(@NotNull Player player) {
			this.player = player;
		}

		public @NotNull Player getPlayer() {
			return player;
		}

		public @NotNull List<String> getReturnValues() {
			return returnValues;
		}

		public void setReturnValues(@NotNull List<String> returnValues) {
			this.returnValues = returnValues;
		}

		@Override
		public HandlerList getHandlers() {
			return null;
		}

	}

}

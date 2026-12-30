package com.github.hapily04.skriptminestom;

import ch.njol.skript.Skript;
import ch.njol.skript.SkriptAddon;
import ch.njol.skript.SkriptConfig;
import ch.njol.skript.events.EffectCommandEvent;
import ch.njol.skript.events.PlayerMoveDerivedEvents;
import ch.njol.skript.events.ServerStopEvent;
import ch.njol.skript.events.UnknownCommandEvent;
import ch.njol.skript.events.minestom.CustomConnectEvent;
import ch.njol.skript.events.wrapper.EventWrapper;
import ch.njol.skript.events.wrapper.marker.MarkerRegistration;
import ch.njol.skript.events.wrapper.marker.PreInstanceEventMarker;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.SkriptEventInfo;
import ch.njol.skript.lang.TriggerItem;
import ch.njol.skript.lang.parser.ParserInstance;
import ch.njol.skript.log.RedirectingLogHandler;
import ch.njol.skript.log.SkriptLogger;
import ch.njol.skript.util.dialog.DialogCallbacks;
import ch.njol.skript.variables.Variables;
import com.github.hapily04.skriptminestom.ban.BanManager;
import com.github.hapily04.skriptminestom.command.SkriptCommand;
import com.github.hapily04.skriptminestom.command.StopCommand;
import com.github.hapily04.skriptminestom.luckperms.LuckPermsLookup;
import com.github.hapily04.skriptminestom.registration.MinestomClasses;
import com.github.hapily04.skriptminestom.registration.MinestomFunctions;
import com.github.hapily04.skriptminestom.util.ServerMetricsTracker;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.minestom.server.MinecraftServer;
import net.minestom.server.command.CommandManager;
import net.minestom.server.command.CommandSender;
import net.minestom.server.command.ConsoleSender;
import net.minestom.server.entity.Player;
import net.minestom.server.event.EventDispatcher;
import net.minestom.server.event.EventNode;
import net.minestom.server.event.player.PlayerChatEvent;
import net.minestom.server.thread.TickThread;
import net.minestom.server.timer.TaskSchedule;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.lang.reflect.Constructor;
import java.net.URISyntaxException;
import java.util.*;

import static com.github.hapily04.skriptminestom.util.MessageUtils.SKRIPT_MINI_MESSAGE;

public class SkriptMinestom {

	public static final String DEFAULT_BRAND_NAME = "Skript-Minestom";

	private static volatile Thread schedulerThread;
	/**
	 * Boots Skript, registering its event listeners on the provided {@link EventNode}.
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void initSkript(EventNode<net.minestom.server.event.Event> node, Runnable integrations) throws URISyntaxException {
		schedulerThread = Thread.currentThread();
		Bukkit.setPrimaryThreadCheck(() -> {
			Thread current = Thread.currentThread();
			return current instanceof TickThread || current == schedulerThread;
		});
		Bukkit.setTicker(tick -> MinecraftServer.getSchedulerManager().scheduleTask(() -> {
			schedulerThread = Thread.currentThread();
			tick.run();
		}, TaskSchedule.tick(1), TaskSchedule.tick(1))); // tick on minestom's thread
		Bukkit.getScheduler(); // initialize scheduler
		File serverDir = Bukkit.getServer().getServerDirectory();
		if (serverDir != null) {
			java.nio.file.Path root = serverDir.toPath().getParent();
			BanManager.init(root != null ? root : serverDir.toPath());
		}

		PluginManager pluginManager = Bukkit.getPluginManager();
		File skriptFile = new File(Skript.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		File minestomFile = new File(SkriptMinestom.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		Skript skript = (Skript) pluginManager.loadPlugin(skriptFile);
		Skript.onRegistration(() -> {
			if (!minestomFile.equals(skriptFile)) {
				org.skriptlang.skript.util.ClassLoader.loadClasses(SkriptMinestom.class, minestomFile, "ch.njol.skript",
					"conditions", "effects", "events", "expressions", "literals", "sections", "structures");
			}
			MinestomClasses.register();
			MinestomFunctions.register();
			MarkerRegistration.register();
			integrations.run();
		});
		skript.setEnabled(true);
		skript.onEnable(); // have to manually initialize, addons are initialized on their own
		//Skript.getAddonInstance(true).UNSAFE_setLanguageFileDirectory("minestomlang"); // todo figure out how to do this if lang file is used
		Skript.closeUnsafeSkript();

		// init events
		EventNode<net.minestom.server.event.Event> skriptEventNode = EventNode.all("skript-user-events").setPriority(50);
		node.addChild(skriptEventNode);
		Set<Class<? extends Event>> listeningFor = new HashSet<>();
		for (SkriptEventInfo<?> eventInfo : Skript.getEvents()) {
			for (Class<? extends Event> bukkitEventClazz : eventInfo.events) {
				if (!EventWrapper.class.isAssignableFrom(bukkitEventClazz)) continue;
				if (!listeningFor.add(bukkitEventClazz)) continue;
				Constructor<? extends Event> constructor = null;
				Class<? extends Event> eventType = null;
				for (Constructor<?> c :  bukkitEventClazz.getDeclaredConstructors()) {
					Class<?>[] parameters =  c.getParameterTypes();
					if (parameters.length != 1) continue;
					constructor = (Constructor<? extends Event>) c;
					eventType = (Class<? extends Event>) parameters[0];
				}
				if (constructor == null) continue;
				var wrapper = constructor;
				EventNode<net.minestom.server.event.Event> targetNode = PreInstanceEventMarker.class.isAssignableFrom(bukkitEventClazz)
					? node
					: skriptEventNode;
				targetNode.addListener(eventType.asSubclass(net.minestom.server.event.Event.class), event -> {
					try {
                        pluginManager.callEvent(wrapper.newInstance(event));
                    } catch (ReflectiveOperationException error) {
                        throw new IllegalStateException(error);
                    }
				});
			}
		}
		DialogCallbacks.listen(skriptEventNode);
		PlayerMoveDerivedEvents.listen(skriptEventNode);
		ServerMetricsTracker.listen(node);
	}

	public static void initEffectCommands(EventNode<net.minestom.server.event.Event> node) {
		node.addListener(PlayerChatEvent.class, event -> {
			if (!SkriptConfig.enableEffectCommands.value()) return;
			Player player = event.getPlayer();
			if (!LuckPermsLookup.hasPermission(player, "skript.effectcommands")) return;
			String message = event.getRawMessage();
			if (!message.startsWith(SkriptConfig.effectCommandToken.value())) return;
			event.setCancelled(true);
			parseAndExecuteEffectCommand(player, message);
		});

		MinecraftServer.getCommandManager().setUnknownCommandCallback((sender, command) -> {
			if (sender instanceof ConsoleSender && SkriptConfig.enableEffectCommands.value()
				&& command.startsWith(SkriptConfig.effectCommandToken.value())) {
				parseAndExecuteEffectCommand(sender, command);
				return;
			}
			Bukkit.getPluginManager().callEvent(new UnknownCommandEvent(sender, command));
		});
	}

	private static void parseAndExecuteEffectCommand(CommandSender sender, String input) {
		input = input.substring(1);

		EffectCommandEvent effectCommandEvent = new EffectCommandEvent(sender, input);
		Bukkit.getPluginManager().callEvent(effectCommandEvent);
		if (effectCommandEvent.isCancelled()) return;
		try (RedirectingLogHandler log = new RedirectingLogHandler(sender, null)) {
			SkriptLogger.startLogHandler(log);
			ParserInstance parserInstance = ParserInstance.get();
			parserInstance.setCurrentEvent("effect command", EffectCommandEvent.class);
			Effect effect = Effect.parse(input, null);
			TagResolver effectCommand = Placeholder.unparsed("effect_command", input);
			if (effect != null) {
				sender.sendMessage(SKRIPT_MINI_MESSAGE.deserialize("<skript_minestom_tag> <base_grey>Executing effect command: <yellow><effect_command>", effectCommand));
				if (SkriptConfig.logEffectCommands.value()) {
					String senderIdentifier = sender instanceof Player player ? player.getUsername() : "Console";
					MinecraftServer.getCommandManager().getConsoleSender().sendMessage(senderIdentifier + " issued effect command: " + input);
				}
				TriggerItem.walk(effect, effectCommandEvent);
				Variables.removeLocals(effectCommandEvent);
			} else sender.sendMessage(SKRIPT_MINI_MESSAGE.deserialize("<skript_minestom_tag> <error_color>Couldn't find an effect under '<yellow><effect_command><error_color>'.", effectCommand));
		}
	}

	/**
	 * Registers {@code /skript} and routes unknown commands to {@link UnknownCommandEvent}.
	 */
	public static void initCommands() {
		CommandManager commandManager = MinecraftServer.getCommandManager();
		commandManager.register(new SkriptCommand());
		// unknown command callback moved to initEffectCommands
	}

	public static void initStopCommand() {
		MinecraftServer.getCommandManager().register(new StopCommand());
	}

	/**
	 * Fires {@link CustomConnectEvent} for a connecting player, returning {@code false} if
	 * the event kicked them (in which case the caller should reject the connection).
	 */
	public static boolean fireConnectEvent(Player player) {
		Component banMessage = BanManager.checkConnectionBan(player);
		if (banMessage != null) {
			player.kick(banMessage);
			return false;
		}
		CustomConnectEvent connectEvent = new CustomConnectEvent(player);
		EventDispatcher.call(connectEvent);
		return !connectEvent.isKicked();
	}

	/**
	 * Runs the shutdown sequence for strictly the Skript plugin, and installed addons.
	 */
	public static void shutdown() {
		schedulerThread = Thread.currentThread();
		PluginManager pluginManager = Bukkit.getPluginManager();
		pluginManager.callEvent(new ServerStopEvent());

		Collection<SkriptAddon> addons = Skript.getAddons();
		Plugin skript = pluginManager.getPlugin("Skript");
		if (skript != null) pluginManager.disablePlugin(skript);
		for (SkriptAddon addon : addons) {
			pluginManager.disablePlugin(addon.plugin);
		}

	}

	public static @Nullable LuckPerms getLuckPerms() {
		try {
			return LuckPermsProvider.get();
		} catch (IllegalStateException e) {
			return null;
		}
	}

}

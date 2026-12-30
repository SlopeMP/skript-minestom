package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.PlayerInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.event.player.PlayerPluginMessageEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class PlayerPluginMessageWrapper extends EventWrapper<PlayerPluginMessageEvent> implements PlayerInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(PlayerPluginMessageWrapper.class, String.class)
			.patterns("channel", "identifier")
			.getter(from -> from.event.getIdentifier())
			.build());
		EventValues.registerEventValue(EventValue.builder(PlayerPluginMessageWrapper.class, String.class)
			.patterns("message")
			.getter(from -> from.event.getMessageString())
			.build());
	}

	public PlayerPluginMessageWrapper(PlayerPluginMessageEvent event) {
		super(event);
	}

}

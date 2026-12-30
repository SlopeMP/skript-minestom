package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.InventoryEventMarker;
import ch.njol.skript.events.wrapper.marker.PlayerInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.event.player.PlayerAnvilInputEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class PlayerAnvilInputWrapper extends EventWrapper<PlayerAnvilInputEvent> implements PlayerInstanceEventMarker, InventoryEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(PlayerAnvilInputWrapper.class, String.class)
			.patterns("input", "anvil-input", "text")
			.getter(from -> from.event.getInput())
			.build());
		EventValues.registerEventValue(EventValue.simple(PlayerAnvilInputWrapper.class, String.class,
			from -> from.event.getInput()));
	}

	public PlayerAnvilInputWrapper(PlayerAnvilInputEvent event) {
		super(event);
	}

}

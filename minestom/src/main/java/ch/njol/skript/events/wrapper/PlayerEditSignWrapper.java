package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.BlockEventMarker;
import ch.njol.skript.events.wrapper.marker.PlayerInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.event.player.PlayerEditSignEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class PlayerEditSignWrapper extends EventWrapper<PlayerEditSignEvent> implements PlayerInstanceEventMarker, BlockEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(PlayerEditSignWrapper.class, String[].class)
			.patterns("lines", "sign-lines")
			.getter(from -> from.event.getLines().toArray(new String[0]))
			.build());
	}

	public PlayerEditSignWrapper(PlayerEditSignEvent event) {
		super(event);
	}

}

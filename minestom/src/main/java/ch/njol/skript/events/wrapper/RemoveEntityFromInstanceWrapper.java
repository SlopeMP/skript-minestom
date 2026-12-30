package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.EntityInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.entity.Player;
import net.minestom.server.event.instance.RemoveEntityFromInstanceEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class RemoveEntityFromInstanceWrapper extends EventWrapper<RemoveEntityFromInstanceEvent> implements EntityInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.simple(RemoveEntityFromInstanceWrapper.class, Player.class,
			from -> from.event.getEntity() instanceof Player player ? player : null));
	}

	public RemoveEntityFromInstanceWrapper(RemoveEntityFromInstanceEvent event) {
		super(event);
	}

}

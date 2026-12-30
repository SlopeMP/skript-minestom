package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.EntityEventMarker;
import ch.njol.skript.events.wrapper.marker.InstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.entity.Player;
import net.minestom.server.event.instance.AddEntityToInstanceEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class AddEntityToInstanceWrapper extends EventWrapper<AddEntityToInstanceEvent> implements InstanceEventMarker, EntityEventMarker {

	static {
		EventValues.registerEventValue(EventValue.simple(AddEntityToInstanceWrapper.class, Player.class,
			from -> from.event.getEntity() instanceof Player player ? player : null));
	}

	public AddEntityToInstanceWrapper(AddEntityToInstanceEvent event) {
		super(event);
	}

}

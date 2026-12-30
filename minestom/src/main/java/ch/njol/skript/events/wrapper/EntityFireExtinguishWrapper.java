package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.EntityInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.entity.Player;
import net.minestom.server.event.entity.EntityFireExtinguishEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class EntityFireExtinguishWrapper extends EventWrapper<EntityFireExtinguishEvent> implements EntityInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.simple(EntityFireExtinguishWrapper.class, Player.class,
			from -> from.event.getEntity() instanceof Player player ? player : null));
		EventValues.registerEventValue(EventValue.builder(EntityFireExtinguishWrapper.class, Boolean.class)
			.patterns("natural")
			.getter(from -> from.event.isNatural())
			.build());
	}

	public EntityFireExtinguishWrapper(EntityFireExtinguishEvent event) {
		super(event);
	}

}

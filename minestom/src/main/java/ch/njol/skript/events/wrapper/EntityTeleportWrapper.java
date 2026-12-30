package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.EntityEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.event.entity.EntityTeleportEvent;
import net.minestom.server.instance.Instance;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class EntityTeleportWrapper extends EventWrapper<EntityTeleportEvent> implements EntityEventMarker {

	static {
		EventValues.registerEventValue(EventValue.simple(EntityTeleportWrapper.class, Player.class,
			from -> from.event.getEntity() instanceof Player player ? player : null));
		EventValues.registerEventValue(EventValue.simple(EntityTeleportWrapper.class, Instance.class,
			from -> from.event.getEntity().getInstance()));
		EventValues.registerEventValue(EventValue.builder(EntityTeleportWrapper.class, Pos.class)
			.getter(from -> from.event.getEntity().getPosition())
			.build());
		EventValues.registerEventValue(EventValue.builder(EntityTeleportWrapper.class, Pos.class)
			.getter(from -> from.event.getNewPosition())
			.time(EventValue.Time.FUTURE)
			.build());
	}

	public EntityTeleportWrapper(EntityTeleportEvent event) {
		super(event);
	}

}

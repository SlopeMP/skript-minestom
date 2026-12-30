package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.EntityInstanceEventMarker;
import net.minestom.server.event.entity.EntityDespawnEvent;

public class EntityDespawnWrapper extends EventWrapper<EntityDespawnEvent> implements EntityInstanceEventMarker {

	public EntityDespawnWrapper(EntityDespawnEvent event) {
		super(event);
	}

}

package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.InstanceEventMarker;
import net.minestom.server.event.instance.InstanceUnregisterEvent;

public class InstanceUnregisterWrapper extends EventWrapper<InstanceUnregisterEvent> implements InstanceEventMarker {

	public InstanceUnregisterWrapper(InstanceUnregisterEvent event) {
		super(event);
	}

}

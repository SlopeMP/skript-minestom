package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.InstanceEventMarker;
import net.minestom.server.event.instance.InstanceRegisterEvent;

public class InstanceRegisterWrapper extends EventWrapper<InstanceRegisterEvent> implements InstanceEventMarker {

	public InstanceRegisterWrapper(InstanceRegisterEvent event) {
		super(event);
	}

}

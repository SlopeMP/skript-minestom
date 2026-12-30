package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.BlockEventMarker;
import ch.njol.skript.events.wrapper.marker.InstanceEventMarker;
import net.minestom.server.event.instance.InstanceBlockUpdateEvent;

public class InstanceBlockUpdateWrapper extends EventWrapper<InstanceBlockUpdateEvent> implements InstanceEventMarker, BlockEventMarker {

	public InstanceBlockUpdateWrapper(InstanceBlockUpdateEvent event) {
		super(event);
	}

}

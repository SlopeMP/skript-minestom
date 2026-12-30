package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.InstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.event.instance.InstanceChunkLoadEvent;
import net.minestom.server.instance.Chunk;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class InstanceChunkLoadWrapper extends EventWrapper<InstanceChunkLoadEvent> implements InstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.simple(InstanceChunkLoadWrapper.class, Chunk.class,
			from -> from.event.getChunk()));
	}

	public InstanceChunkLoadWrapper(InstanceChunkLoadEvent event) {
		super(event);
	}

}

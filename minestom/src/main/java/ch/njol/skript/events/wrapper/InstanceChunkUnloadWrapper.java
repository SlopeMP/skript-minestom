package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.InstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.event.instance.InstanceChunkUnloadEvent;
import net.minestom.server.instance.Chunk;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class InstanceChunkUnloadWrapper extends EventWrapper<InstanceChunkUnloadEvent> implements InstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.simple(InstanceChunkUnloadWrapper.class, Chunk.class,
			from -> from.event.getChunk()));
	}

	public InstanceChunkUnloadWrapper(InstanceChunkUnloadEvent event) {
		super(event);
	}

}

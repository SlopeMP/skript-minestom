package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.BlockEventMarker;
import ch.njol.skript.events.wrapper.marker.PlayerInstanceEventMarker;
import net.minestom.server.event.player.PlayerCancelDiggingEvent;

public class PlayerCancelDiggingWrapper extends EventWrapper<PlayerCancelDiggingEvent> implements PlayerInstanceEventMarker, BlockEventMarker {

	public PlayerCancelDiggingWrapper(PlayerCancelDiggingEvent event) {
		super(event);
	}

}

package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.PlayerInstanceEventMarker;
import net.minestom.server.event.player.PlayerLeaveBedEvent;

public class PlayerLeaveBedWrapper extends EventWrapper<PlayerLeaveBedEvent> implements PlayerInstanceEventMarker {

	public PlayerLeaveBedWrapper(PlayerLeaveBedEvent event) {
		super(event);
	}

}

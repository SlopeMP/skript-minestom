package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.PlayerEventMarker;
import net.minestom.server.event.player.PlayerSettingsChangeEvent;

public class PlayerSettingsChangeWrapper extends EventWrapper<PlayerSettingsChangeEvent> implements PlayerEventMarker {

	public PlayerSettingsChangeWrapper(PlayerSettingsChangeEvent event) {
		super(event);
	}

}

package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.PlayerEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.kyori.adventure.resource.ResourcePackStatus;
import net.minestom.server.event.player.PlayerResourcePackStatusEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

import java.util.UUID;

public class PlayerResourcePackStatusWrapper extends EventWrapper<PlayerResourcePackStatusEvent> implements PlayerEventMarker {

	static {
		EventValues.registerEventValue(EventValue.simple(PlayerResourcePackStatusWrapper.class, ResourcePackStatus.class,
			from -> from.event.getStatus()));
		EventValues.registerEventValue(EventValue.simple(PlayerResourcePackStatusWrapper.class, UUID.class,
			from -> from.event.getPackUuid()));
	}

	public PlayerResourcePackStatusWrapper(PlayerResourcePackStatusEvent event) {
		super(event);
	}

}

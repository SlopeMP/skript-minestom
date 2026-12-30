package ch.njol.skript.events.wrapper;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.events.wrapper.marker.PlayerEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.event.player.OutgoingTransferEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class OutgoingTransferWrapper extends EventWrapper<OutgoingTransferEvent> implements PlayerEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(OutgoingTransferWrapper.class, String.class)
			.patterns("host", "address")
			.getter(from -> from.event.getHost())
			.registerChanger(Changer.ChangeMode.SET, (event, value) -> event.event.setHost(value))
			.build());
		EventValues.registerEventValue(EventValue.builder(OutgoingTransferWrapper.class, Integer.class)
			.patterns("port")
			.getter(from -> from.event.getPort())
			.registerChanger(Changer.ChangeMode.SET, (event, value) -> event.event.setPort(value))
			.build());
	}

	public OutgoingTransferWrapper(OutgoingTransferEvent event) {
		super(event);
	}

}

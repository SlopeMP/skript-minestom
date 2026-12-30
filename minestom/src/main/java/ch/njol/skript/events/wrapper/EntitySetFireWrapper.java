package ch.njol.skript.events.wrapper;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.events.wrapper.marker.EntityInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import ch.njol.skript.util.Timespan;
import com.github.hapily04.skriptminestom.util.NumberUtils;
import net.minestom.server.entity.Player;
import net.minestom.server.event.entity.EntitySetFireEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class EntitySetFireWrapper extends EventWrapper<EntitySetFireEvent> implements EntityInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.simple(EntitySetFireWrapper.class, Player.class,
			from -> from.event.getEntity() instanceof Player player ? player : null));
		EventValues.registerEventValue(EventValue.builder(EntitySetFireWrapper.class, Timespan.class)
			.getter(from -> NumberUtils.timespanFrom(from.event.getFireTicks()))
			.registerChanger(Changer.ChangeMode.SET, (event, value) ->
				event.event.setFireTicks((int) Math.max(0, NumberUtils.ticksFrom(value))))
			.build());
		EventValues.registerEventValue(EventValue.builder(EntitySetFireWrapper.class, Integer.class)
			.patterns("fire-ticks")
			.getter(from -> from.event.getFireTicks())
			.registerChanger(Changer.ChangeMode.SET, (event, value) ->
				event.event.setFireTicks(Math.max(0, value)))
			.build());
	}

	public EntitySetFireWrapper(EntitySetFireEvent event) {
		super(event);
	}

}

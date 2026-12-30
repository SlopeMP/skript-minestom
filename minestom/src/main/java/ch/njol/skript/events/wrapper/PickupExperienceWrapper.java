package ch.njol.skript.events.wrapper;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.events.wrapper.marker.PlayerInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.entity.Entity;
import net.minestom.server.event.item.PickupExperienceEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class PickupExperienceWrapper extends EventWrapper<PickupExperienceEvent> implements PlayerInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(PickupExperienceWrapper.class, Number.class)
			.patterns("experience", "xp")
			.getter(from -> (int) from.event.getExperienceCount())
			.registerChanger(Changer.ChangeMode.SET, (event, value) ->
				event.event.setExperienceCount((short) Math.max(0, Math.min(Short.MAX_VALUE, value.intValue()))))
			.build());
		EventValues.registerEventValue(EventValue.builder(PickupExperienceWrapper.class, Entity.class)
			.patterns("orb", "experience-orb")
			.getter(from -> from.event.getExperienceOrb())
			.build());
	}

	public PickupExperienceWrapper(PickupExperienceEvent event) {
		super(event);
	}

}

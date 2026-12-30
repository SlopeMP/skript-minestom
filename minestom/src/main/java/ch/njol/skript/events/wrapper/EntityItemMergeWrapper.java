package ch.njol.skript.events.wrapper;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.events.wrapper.marker.EntityInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import ch.njol.skript.util.Item;
import net.minestom.server.entity.Entity;
import net.minestom.server.event.entity.EntityItemMergeEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class EntityItemMergeWrapper extends EventWrapper<EntityItemMergeEvent> implements EntityInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(EntityItemMergeWrapper.class, Entity.class)
			.patterns("merged", "target")
			.getter(from -> from.event.getMerged())
			.build());
		EventValues.registerEventValue(EventValue.builder(EntityItemMergeWrapper.class, Item.class)
			.getter(from -> new Item(from.event.getResult()))
			.registerChanger(Changer.ChangeMode.SET, (event, value) ->
				event.event.setResult(value.getItem()))
			.build());
	}

	public EntityItemMergeWrapper(EntityItemMergeEvent event) {
		super(event);
	}

}

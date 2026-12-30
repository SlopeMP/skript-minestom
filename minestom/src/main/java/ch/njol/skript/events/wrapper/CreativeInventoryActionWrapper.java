package ch.njol.skript.events.wrapper;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.events.wrapper.marker.PlayerInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import ch.njol.skript.util.Item;
import net.minestom.server.event.inventory.CreativeInventoryActionEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class CreativeInventoryActionWrapper extends EventWrapper<CreativeInventoryActionEvent> implements PlayerInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(CreativeInventoryActionWrapper.class, Item.class)
			.getter(from -> new Item(from.event.getClickedItem()))
			.registerChanger(Changer.ChangeMode.SET, (event, value) -> event.event.setClickedItem(value.getItem()))
			.build());
		EventValues.registerEventValue(EventValue.builder(CreativeInventoryActionWrapper.class, Integer.class)
			.patterns("slot-index")
			.getter(from -> from.event.getSlot())
			.build());
	}

	public CreativeInventoryActionWrapper(CreativeInventoryActionEvent event) {
		super(event);
	}

}

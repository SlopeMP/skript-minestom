package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.InventoryEventMarker;
import ch.njol.skript.registrations.EventValues;
import ch.njol.skript.util.Item;
import ch.njol.skript.util.Slot;
import net.minestom.server.event.inventory.InventoryItemChangeEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class InventoryItemChangeWrapper extends EventWrapper<InventoryItemChangeEvent> implements InventoryEventMarker {

	static {
		EventValues.registerEventValue(EventValue.simple(InventoryItemChangeWrapper.class, Slot.class,
			from -> new Slot(from.event.getNewItem(), from.event.getInventory(), from.event.getSlot())));
		EventValues.registerEventValue(EventValue.builder(InventoryItemChangeWrapper.class, Item.class)
			.getter(from -> new Item(from.event.getPreviousItem()))
			.time(EventValue.Time.PAST)
			.build());
		EventValues.registerEventValue(EventValue.builder(InventoryItemChangeWrapper.class, Item.class)
			.getter(from -> new Item(from.event.getNewItem()))
			.build());
		EventValues.registerEventValue(EventValue.builder(InventoryItemChangeWrapper.class, Integer.class)
			.patterns("slot-index")
			.getter(from -> from.event.getSlot())
			.build());
	}

	public InventoryItemChangeWrapper(InventoryItemChangeEvent event) {
		super(event);
	}

}

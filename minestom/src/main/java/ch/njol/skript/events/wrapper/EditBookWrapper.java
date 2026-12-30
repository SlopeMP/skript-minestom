package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.ItemEventMarker;
import ch.njol.skript.events.wrapper.marker.PlayerInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import net.minestom.server.event.book.EditBookEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class EditBookWrapper extends EventWrapper<EditBookEvent> implements PlayerInstanceEventMarker, ItemEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(EditBookWrapper.class, String.class)
			.patterns("title", "book-title")
			.getter(from -> from.event.getTitle())
			.build());
		EventValues.registerEventValue(EventValue.builder(EditBookWrapper.class, String[].class)
			.patterns("pages", "book-pages")
			.getter(from -> from.event.getPages().toArray(new String[0]))
			.build());
		EventValues.registerEventValue(EventValue.builder(EditBookWrapper.class, Boolean.class)
			.patterns("signed")
			.getter(from -> from.event.isSigned())
			.build());
	}

	public EditBookWrapper(EditBookEvent event) {
		super(event);
	}

}

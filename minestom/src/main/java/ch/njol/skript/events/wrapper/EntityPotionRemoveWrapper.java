package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.EntityInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import ch.njol.skript.util.Timespan;
import com.github.hapily04.skriptminestom.util.NumberUtils;
import net.minestom.server.entity.Player;
import net.minestom.server.event.entity.EntityPotionRemoveEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class EntityPotionRemoveWrapper extends EventWrapper<EntityPotionRemoveEvent> implements EntityInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.simple(EntityPotionRemoveWrapper.class, Player.class,
			from -> from.event.getEntity() instanceof Player player ? player : null));
		EventValues.registerEventValue(EventValue.builder(EntityPotionRemoveWrapper.class, String.class)
			.patterns("potion-effect", "effect-name")
			.getter(from -> from.event.getPotion().effect().name())
			.build());
		EventValues.registerEventValue(EventValue.builder(EntityPotionRemoveWrapper.class, Integer.class)
			.patterns("amplifier", "tier")
			.getter(from -> (int) from.event.getPotion().amplifier())
			.build());
		EventValues.registerEventValue(EventValue.builder(EntityPotionRemoveWrapper.class, Timespan.class)
			.patterns("duration")
			.getter(from -> NumberUtils.timespanFrom(Math.max(0, from.event.getPotion().duration())))
			.build());
	}

	public EntityPotionRemoveWrapper(EntityPotionRemoveEvent event) {
		super(event);
	}

}

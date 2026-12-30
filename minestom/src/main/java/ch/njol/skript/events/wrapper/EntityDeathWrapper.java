package ch.njol.skript.events.wrapper;

import ch.njol.skript.events.wrapper.marker.EntityInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import ch.njol.skript.util.DamageCause;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.event.entity.EntityDeathEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class EntityDeathWrapper extends EventWrapper<EntityDeathEvent> implements EntityInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(EntityDeathWrapper.class, Entity.class)
			.patterns("victim")
			.getter(from -> from.event.getEntity())
			.build());
		EventValues.registerEventValue(EventValue.builder(EntityDeathWrapper.class, Entity.class)
			.patterns("attacker")
			.getter(from -> {
				if (!(from.event.getEntity() instanceof LivingEntity living)) return null;
				Damage last = living.getLastDamageSource();
				if (last == null) return null;
				return last.getAttacker() != null ? last.getAttacker() : last.getSource();
			})
			.build());
		EventValues.registerEventValue(EventValue.builder(EntityDeathWrapper.class, DamageCause.class)
			.patterns("damage-cause", "damage-type")
			.getter(from -> {
				if (!(from.event.getEntity() instanceof LivingEntity living)) return null;
				Damage last = living.getLastDamageSource();
				return last != null ? DamageCause.of(last.getType()) : null;
			})
			.build());
		EventValues.registerEventValue(EventValue.simple(EntityDeathWrapper.class, DamageCause.class, from -> {
			if (!(from.event.getEntity() instanceof LivingEntity living)) return null;
			Damage last = living.getLastDamageSource();
			return last != null ? DamageCause.of(last.getType()) : null;
		}));
	}

	public EntityDeathWrapper(EntityDeathEvent event) {
		super(event);
	}

}

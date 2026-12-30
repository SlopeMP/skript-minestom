package ch.njol.skript.events.wrapper;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.events.wrapper.marker.EntityInstanceEventMarker;
import ch.njol.skript.events.wrapper.marker.PreInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import ch.njol.skript.util.DamageCause;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.event.entity.EntityDamageEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class EntityDamageWrapper extends EventWrapper<EntityDamageEvent> implements EntityInstanceEventMarker, PreInstanceEventMarker {

	private final float initialAmount;

	static {
		EventValues.registerEventValue(EventValue.simple(EntityDamageWrapper.class, Player.class,
			from -> from.event.getEntity() instanceof Player player ? player : null));
		EventValues.registerEventValue(EventValue.simple(EntityDamageWrapper.class, LivingEntity.class,
			from -> from.event.getEntity()));
		EventValues.registerEventValue(EventValue.builder(EntityDamageWrapper.class, Entity.class)
			.patterns("victim")
			.getter(from -> from.event.getEntity())
			.build());
		EventValues.registerEventValue(EventValue.builder(EntityDamageWrapper.class, Entity.class)
			.patterns("attacker")
			.getter(from -> {
				Damage damage = from.event.getDamage();
				return damage.getAttacker() != null ? damage.getAttacker() : damage.getSource();
			})
			.build());
		EventValues.registerEventValue(EventValue.builder(EntityDamageWrapper.class, Entity.class)
			.patterns("projectile")
			.getter(from -> {
				Damage damage = from.event.getDamage();
				Entity source = damage.getSource();
				if (source != null && source != damage.getAttacker()) return source;
				return null;
			})
			.build());
		EventValues.registerEventValue(EventValue.builder(EntityDamageWrapper.class, Number.class)
			.patterns("damage")
			.getter(from -> from.event.getDamage().getAmount())
			.registerChanger(Changer.ChangeMode.SET, (event, value) ->
				event.event.getDamage().setAmount(Math.max(0f, value.floatValue())))
			.registerChanger(Changer.ChangeMode.ADD, (event, value) ->
				event.event.getDamage().setAmount(Math.max(0f, event.event.getDamage().getAmount() + value.floatValue())))
			.registerChanger(Changer.ChangeMode.REMOVE, (event, value) ->
				event.event.getDamage().setAmount(Math.max(0f, event.event.getDamage().getAmount() - value.floatValue())))
			.registerChanger(Changer.ChangeMode.RESET, (event, value) ->
				event.event.getDamage().setAmount(event.initialAmount))
			.build());
		EventValues.registerEventValue(EventValue.builder(EntityDamageWrapper.class, DamageCause.class)
			.patterns("damage-cause", "damage-type")
			.getter(from -> DamageCause.of(from.event.getDamage().getType()))
			.build());
		EventValues.registerEventValue(EventValue.simple(EntityDamageWrapper.class, DamageCause.class,
			from -> DamageCause.of(from.event.getDamage().getType())));
		EventValues.registerEventValue(EventValue.builder(EntityDamageWrapper.class, Boolean.class)
			.patterns("animate")
			.getter(from -> from.event.shouldAnimate())
			.registerChanger(Changer.ChangeMode.SET, (event, value) -> event.event.setAnimation(value))
			.build());
	}

	public EntityDamageWrapper(EntityDamageEvent event) {
		super(event);
		this.initialAmount = event.getDamage().getAmount();
	}

	public float getInitialAmount() {
		return initialAmount;
	}

}

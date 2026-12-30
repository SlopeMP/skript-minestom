package ch.njol.skript.events.wrapper;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.events.wrapper.marker.PlayerInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import ch.njol.skript.util.ComponentWrapper;
import ch.njol.skript.util.DamageCause;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.event.player.PlayerDeathEvent;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class PlayerDeathWrapper extends EventWrapper<PlayerDeathEvent> implements PlayerInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(PlayerDeathWrapper.class, Entity.class)
			.patterns("victim")
			.getter(from -> from.event.getPlayer())
			.build());
		EventValues.registerEventValue(EventValue.builder(PlayerDeathWrapper.class, Entity.class)
			.patterns("attacker")
			.getter(from -> {
				Damage last = from.event.getPlayer().getLastDamageSource();
				if (last == null) return null;
				return last.getAttacker() != null ? last.getAttacker() : last.getSource();
			})
			.build());
		EventValues.registerEventValue(EventValue.builder(PlayerDeathWrapper.class, DamageCause.class)
			.patterns("damage-cause", "damage-type")
			.getter(from -> {
				Damage last = from.event.getPlayer().getLastDamageSource();
				return last != null ? DamageCause.of(last.getType()) : null;
			})
			.build());
		EventValues.registerEventValue(EventValue.simple(PlayerDeathWrapper.class, DamageCause.class, from -> {
			Damage last = from.event.getPlayer().getLastDamageSource();
			return last != null ? DamageCause.of(last.getType()) : null;
		}));
		EventValues.registerEventValue(EventValue.builder(PlayerDeathWrapper.class, ComponentWrapper.class)
			.patterns("death-message")
			.getter(from -> ComponentWrapper.toWrapper(from.event.getChatMessage()))
			.registerChanger(Changer.ChangeMode.SET, (event, value) ->
				event.event.setChatMessage(value == null ? null : value.getComponent()))
			.registerChanger(Changer.ChangeMode.DELETE, (event, value) ->
				event.event.setChatMessage(null))
			.build());
		EventValues.registerEventValue(EventValue.builder(PlayerDeathWrapper.class, ComponentWrapper.class)
			.patterns("death-screen-text", "death-text")
			.getter(from -> ComponentWrapper.toWrapper(from.event.getDeathText()))
			.registerChanger(Changer.ChangeMode.SET, (event, value) ->
				event.event.setDeathText(value == null ? null : value.getComponent()))
			.registerChanger(Changer.ChangeMode.DELETE, (event, value) ->
				event.event.setDeathText(null))
			.build());
	}

	public PlayerDeathWrapper(PlayerDeathEvent event) {
		super(event);
	}

}

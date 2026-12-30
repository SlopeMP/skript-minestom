package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.EntityDamageWrapper;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.event.entity.EntityDamageEvent;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Damage")
@Description("""
	Called when a living entity receives damage, e.g. by an attack from another entity, in lava, by falling, etc.
	Use 'attacker' for the damaging entity, 'victim' for the damaged entity, 'damage' for the amount, and 'damage cause' for the cause.""")
@Examples("""
	on damage:
		cancel event
	on damage of player:
		if damage cause is fall:
			cancel event
	on damage of zombie by player:
		set damage to damage * 2""")
public class EvtDamage extends SkriptEvent {

	static {
		Skript.registerEvent("Damage", EvtDamage.class, EntityDamageWrapper.class,
			"damag(e|ing) [of %-entitytypes%] [by %-entitytypes%]");
	}

	private @Nullable Literal<EntityType> victimTypes;
	private @Nullable Literal<EntityType> attackerTypes;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult) {
		victimTypes = (Literal<EntityType>) args[0];
		attackerTypes = (Literal<EntityType>) args[1];
		return true;
	}

	@Override
	public boolean check(Event event) {
		if (!(event instanceof EntityDamageWrapper wrapper)) return false;
		EntityDamageEvent e = wrapper.getEvent();
		if (!matches(victimTypes, e.getEntity())) return false;
		if (attackerTypes != null) {
			Damage damage = e.getDamage();
			Entity attacker = damage.getAttacker() != null ? damage.getAttacker() : damage.getSource();
			if (attacker == null || !matches(attackerTypes, attacker)) return false;
		}
		return true;
	}

	private boolean matches(@Nullable Literal<EntityType> filter, Entity entity) {
		if (filter == null) return true;
		EntityType type = entity.getEntityType();
		for (EntityType expected : filter.getAll()) {
			if (expected.equals(type)) return true;
		}
		return false;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "damage"
			+ (victimTypes != null ? " of " + victimTypes.toString(event, debug) : "")
			+ (attackerTypes != null ? " by " + attackerTypes.toString(event, debug) : "");
	}

}

package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.EntityDeathWrapper;
import ch.njol.skript.events.wrapper.PlayerDeathWrapper;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.coll.CollectionUtils;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Death")
@Description("""
	Called when a player or living entity dies.
	For players, 'death message' can be read, modified, or deleted.""")
@Examples("""
	on death:
		broadcast "%victim% died!"
	on death of player:
		set death message to "%player% was defeated!"
	on death of zombie:
		broadcast "A zombie was slain by %attacker%!\"""")
public class EvtDeath extends SkriptEvent {

	static {
		Class<? extends Event>[] eventTypes = CollectionUtils.array(PlayerDeathWrapper.class, EntityDeathWrapper.class);
		Skript.registerEvent("Death", EvtDeath.class, eventTypes, "death [of %-entitytypes%]");
	}

	private @Nullable Literal<EntityType> types;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult) {
		types = (Literal<EntityType>) args[0];
		return true;
	}

	@Override
	public boolean check(Event event) {
		Entity entity;
		if (event instanceof PlayerDeathWrapper playerDeath) {
			entity = playerDeath.getEvent().getPlayer();
		} else if (event instanceof EntityDeathWrapper entityDeath) {
			entity = entityDeath.getEvent().getEntity();
			// Player#kill fires PlayerDeathEvent and then super.kill() fires EntityDeathEvent;
			// skip the duplicate EntityDeathEvent for players.
			if (entity instanceof Player) return false;
		} else {
			return false;
		}
		if (types == null) return true;
		EntityType type = entity.getEntityType();
		for (EntityType expected : types.getAll()) {
			if (expected.equals(type)) return true;
		}
		return false;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "death" + (types != null ? " of " + types.toString(event, debug) : "");
	}

}

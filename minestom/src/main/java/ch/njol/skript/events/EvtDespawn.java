package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.EntityDespawnWrapper;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import net.minestom.server.entity.EntityType;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Entity Despawn")
@Description("Called right before an entity is removed/despawned from an instance.")
@Examples("""
	on despawn:
	on zombie despawn:""")
public class EvtDespawn extends SkriptEvent {

	static {
		Skript.registerEvent("Entity Despawn", EvtDespawn.class, EntityDespawnWrapper.class,
			"[%-entitytypes%] despawn[ing]");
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
		if (!(event instanceof EntityDespawnWrapper wrapper)) return false;
		if (types == null) return true;
		EntityType actual = wrapper.getEvent().getEntity().getEntityType();
		for (EntityType expected : types.getAll()) {
			if (expected.equals(actual)) return true;
		}
		return false;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return (types != null ? types.toString(event, debug) + " " : "") + "despawn";
	}

}

package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.EntityTeleportWrapper;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import net.minestom.server.entity.EntityType;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Teleport")
@Description("""
	Called when an entity or player teleports.
	Use 'event-position' for the previous position and 'future event-position' for the destination.""")
@Examples("""
	on teleport:
		send "Teleported from %event-position% to %future event-position%" to player
	on player teleport:
		broadcast "%player% teleported!\"""")
public class EvtTeleport extends SkriptEvent {

	static {
		Skript.registerEvent("Teleport", EvtTeleport.class, EntityTeleportWrapper.class,
			"[%-entitytypes%] teleport[ing]");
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
		if (!(event instanceof EntityTeleportWrapper wrapper)) return false;
		if (types == null) return true;
		EntityType actual = wrapper.getEvent().getEntity().getEntityType();
		for (EntityType expected : types.getAll()) {
			if (expected.equals(actual)) return true;
		}
		return false;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return (types != null ? types.toString(event, debug) + " " : "") + "teleport";
	}

}

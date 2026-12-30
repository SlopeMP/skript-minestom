package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.PlayerSpawnWrapper;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("World / Instance Change")
@Description("Called when a player changes worlds/instances (spawns into a new instance after initial join).")
@Examples("""
	on world change:
		send "Welcome to your new world!" to player""")
public class EvtWorldChange extends SkriptEvent {

	static {
		Skript.registerEvent("World / Instance Change", EvtWorldChange.class, PlayerSpawnWrapper.class,
			"[player] (world|instance) chang(e|ing)");
	}

	@Override
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult) {
		return true;
	}

	@Override
	public boolean check(Event event) {
		return event instanceof PlayerSpawnWrapper wrapper && !wrapper.getEvent().isFirstSpawn();
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "world change";
	}

}

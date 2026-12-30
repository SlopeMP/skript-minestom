package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Player Jump")
@Description("Called when a player jumps off the ground.")
@Examples("""
	on jump:
		send "Boing!" to player""")
public class EvtJump extends SkriptEvent {

	static {
		Skript.registerEvent("Player Jump", EvtJump.class, PlayerJumpEvent.class,
			"[player] jump[ing]");
	}

	@Override
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult) {
		return true;
	}

	@Override
	public boolean check(Event event) {
		return event instanceof PlayerJumpEvent;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "player jump";
	}

}

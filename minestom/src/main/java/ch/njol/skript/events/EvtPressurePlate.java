package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import net.minestom.server.instance.block.Block;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Pressure Plate / Tripwire")
@Description("Called when a player steps on a pressure plate or trips a tripwire.")
@Examples("""
	on pressure plate:
		send "Stepped on %event-block%!" to player
	on trip:
		send "Tripped a tripwire!" to player""")
public class EvtPressurePlate extends SkriptEvent {

	static {
		Skript.registerEvent("Pressure Plate / Tripwire", EvtPressurePlate.class, PlayerStepEvent.class,
			"[step[ping] on [a]] [pressure] plate",
			"(trip|tripping [on [a]] tripwire)");
	}

	private boolean tripwire;

	@Override
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult) {
		tripwire = matchedPattern == 1;
		return true;
	}

	@Override
	public boolean check(Event event) {
		if (!(event instanceof PlayerStepEvent step)) return false;
		Block block = step.getBlock();
		String path = block.key().value();
		if (tripwire) {
			return path.equals("tripwire") || path.equals("tripwire_hook");
		}
		return path.endsWith("_pressure_plate");
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return tripwire ? "tripwire" : "pressure plate";
	}

}

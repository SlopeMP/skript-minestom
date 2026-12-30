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

import java.util.Map;

@Name("Step / Walk On")
@Description("""
	Called when a player steps or walks onto a block.
	Optionally specify one or more block types to only listen for those blocks.""")
@Examples("""
	on step:
		send "Stepped on %event-block%" to player
	on step on grass block:
		cancel event
	on walk on stone pressure plate or oak pressure plate:
		send "Triggered!" to player""")
public class EvtStep extends SkriptEvent {

	static {
		Skript.registerEvent("Step / Walk On", EvtStep.class, PlayerStepEvent.class,
			"[player] (step[ping]|walk[ing]) [(on|over) %-blocks%]");
	}

	private @Nullable Literal<Block> blocks;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult) {
		blocks = (Literal<Block>) args[0];
		return true;
	}

	@Override
	public boolean check(Event event) {
		if (!(event instanceof PlayerStepEvent stepEvent)) return false;
		if (blocks == null) return true;
		Block stepped = stepEvent.getBlock();
		for (Block candidate : blocks.getAll()) {
			if (matchesBlock(candidate, stepped)) return true;
		}
		return false;
	}

	private static boolean matchesBlock(Block filter, Block actual) {
		if (filter.stateId() == filter.defaultState().stateId()) {
			return filter.compare(actual, Block.Comparator.ID);
		}
		if (!filter.compare(actual, Block.Comparator.ID)) return false;
		Map<String, String> filterProps = filter.properties();
		Map<String, String> actualProps = actual.properties();
		for (Map.Entry<String, String> entry : filterProps.entrySet()) {
			if (!entry.getValue().equals(actualProps.get(entry.getKey()))) return false;
		}
		return true;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "step" + (blocks != null ? " on " + blocks.toString(event, debug) : "");
	}

}

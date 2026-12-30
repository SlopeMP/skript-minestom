package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.PlayerStartDiggingWrapper;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import net.minestom.server.instance.block.Block;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Block Damage / Start Digging")
@Description("Called when a player starts digging (damaging) a block.")
@Examples("""
	on block damage:
		cancel event
	on block damage of obsidian:
		send "Mining obsidian!" to player""")
public class EvtBlockDamage extends SkriptEvent {

	static {
		Skript.registerEvent("Block Damage", EvtBlockDamage.class, PlayerStartDiggingWrapper.class,
			"block damag(e|ing) [[of] %-blocks%]",
			"[player] start digging [[of] %-blocks%]");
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
		if (!(event instanceof PlayerStartDiggingWrapper wrapper)) return false;
		if (blocks == null) return true;
		Block target = wrapper.getEvent().getBlock();
		for (Block filter : blocks.getAll()) {
			if (filter.compare(target, Block.Comparator.ID)) return true;
		}
		return false;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "block damage" + (blocks != null ? " of " + blocks.toString(event, debug) : "");
	}

}

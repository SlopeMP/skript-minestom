package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.PlayerFinishItemUseWrapper;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.util.Item;
import net.minestom.server.item.Material;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Consume / Eat")
@Description("Called when a player finishes consuming (eating or drinking) an item.")
@Examples("""
	on consume:
		send "Yum!" to player
	on eat of golden apple:
		send "Golden apple eaten!" to player""")
public class EvtConsume extends SkriptEvent {

	static {
		Skript.registerEvent("Consume / Eat", EvtConsume.class, PlayerFinishItemUseWrapper.class,
			"[player] (eat[ing]|consum(e|ing)) [[of] %-items%]");
	}

	private @Nullable Literal<Item> items;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult) {
		items = (Literal<Item>) args[0];
		return true;
	}

	@Override
	public boolean check(Event event) {
		if (!(event instanceof PlayerFinishItemUseWrapper wrapper)) return false;
		if (items == null) return true;
		Material actual = wrapper.getEvent().getItemStack().material();
		for (Item item : items.getAll()) {
			if (item.getItem().material().equals(actual)) return true;
		}
		return false;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "consume" + (items != null ? " of " + items.toString(event, debug) : "");
	}

}

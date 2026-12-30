package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.command.CommandSender;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Title - Reset")
@Description("Resets or clears the currently displayed title for players.")
@Examples("""
	reset title of player
	clear titles of all players""")
public class EffResetTitle extends Effect {

	static {
		Skript.registerEffect(EffResetTitle.class,
			"(reset|clear:clear) [the] title[s] [of %senders%]");
	}

	private Expression<CommandSender> senders;
	private boolean clearOnly;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		senders = (Expression<CommandSender>) expressions[0];
		clearOnly = parseResult.hasTag("clear");
		return true;
	}

	@Override
	protected void execute(Event event) {
		for (CommandSender sender : senders.getArray(event)) {
			if (clearOnly) sender.clearTitle();
			else sender.resetTitle();
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return (clearOnly ? "clear" : "reset") + " title of " + senders.toString(event, debug);
	}

}

package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.PlayerCommandWrapper;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.Locale;

@Name("Player Command")
@Description("""
	Called when a player attempts to execute a command.
	Optionally specify a command label (with or without a leading slash) to filter for a specific command.""")
@Examples("""
	on command:
		send "Ran %full command%" to console
	on command "/spawn":
		cancel event""")
public class EvtCommand extends SkriptEvent {

	static {
		Skript.registerEvent("Player Command", EvtCommand.class, PlayerCommandWrapper.class,
			"[player] [execute|run] command [%-string%]");
	}

	private @Nullable String commandFilter;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult) {
		if (args[0] != null) {
			String raw = ((Literal<String>) args[0]).getSingle();
			if (raw != null) {
				String trimmed = raw.trim();
				if (trimmed.startsWith("/")) trimmed = trimmed.substring(1);
				commandFilter = trimmed.toLowerCase(Locale.ENGLISH);
			}
		}
		return true;
	}

	@Override
	public boolean check(Event event) {
		if (!(event instanceof PlayerCommandWrapper wrapper)) return false;
		if (commandFilter == null) return true;
		String raw = wrapper.getEvent().getCommand().trim();
		if (raw.startsWith("/")) raw = raw.substring(1);
		String lower = raw.toLowerCase(Locale.ENGLISH);
		if (commandFilter.contains(" ")) {
			return lower.equals(commandFilter) || lower.startsWith(commandFilter + " ");
		}
		int space = lower.indexOf(' ');
		String label = space >= 0 ? lower.substring(0, space) : lower;
		return label.equals(commandFilter);
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "command" + (commandFilter != null ? " \"" + commandFilter + "\"" : "");
	}

}

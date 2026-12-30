package ch.njol.skript.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.UnknownCommandEvent;
import ch.njol.skript.events.wrapper.PlayerCommandWrapper;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Command")
@Description("The command label, full command string, or command arguments in a command event.")
@Examples("""
	on command:
		send "Label: %command%, Full: %full command%, Args: %command arguments%" to player""")
public class ExprCommand extends SimpleExpression<String> {

	static {
		Skript.registerExpression(ExprCommand.class, String.class, ExpressionType.SIMPLE,
			"[the] (full:full |complete )command",
			"[the] command",
			"[the] command arguments");
	}

	private int mode; // 0 = full, 1 = label, 2 = arguments

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		if (!getParser().isCurrentEvent(PlayerCommandWrapper.class, UnknownCommandEvent.class)) {
			Skript.error("The 'command' expression can only be used in a command event.");
			return false;
		}
		mode = matchedPattern;
		return true;
	}

	@Override
	protected String[] get(Event event) {
		String raw;
		if (event instanceof PlayerCommandWrapper wrapper) {
			raw = wrapper.getEvent().getCommand();
		} else if (event instanceof UnknownCommandEvent unknown) {
			raw = unknown.getCommand();
		} else {
			return new String[0];
		}
		if (raw == null) return new String[0];
		String stripped = raw.startsWith("/") ? raw.substring(1) : raw;
		int space = stripped.indexOf(' ');
		return switch (mode) {
			case 0 -> new String[]{stripped};
			case 1 -> new String[]{space >= 0 ? stripped.substring(0, space) : stripped};
			case 2 -> space >= 0 ? new String[]{stripped.substring(space + 1)} : new String[0];
			default -> new String[0];
		};
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<? extends String> getReturnType() {
		return String.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return switch (mode) {
			case 0 -> "the full command";
			case 1 -> "the command";
			default -> "the command arguments";
		};
	}

}

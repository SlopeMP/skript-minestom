package ch.njol.skript.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import com.github.hapily04.skriptminestom.util.ServerMetricsTracker;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Server TPS / MSPT")
@Description("Returns the server's current ticks per second (TPS) or milliseconds per tick (MSPT).")
@Examples("""
	send "TPS: %tps%, MSPT: %mspt%" to player""")
public class ExprTPS extends SimpleExpression<Number> {

	static {
		Skript.registerExpression(ExprTPS.class, Number.class, ExpressionType.SIMPLE,
			"[the] [server] tps",
			"[the] [server] mspt");
	}

	private boolean mspt;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		mspt = matchedPattern == 1;
		return true;
	}

	@Override
	protected Number[] get(Event event) {
		return new Number[]{mspt ? ServerMetricsTracker.getMspt() : ServerMetricsTracker.getTps()};
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<? extends Number> getReturnType() {
		return Number.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return mspt ? "the mspt" : "the tps";
	}

}

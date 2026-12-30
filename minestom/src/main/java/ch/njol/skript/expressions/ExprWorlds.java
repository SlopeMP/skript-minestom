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
import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.Instance;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("All Worlds / Instances")
@Description("Returns all registered instances/worlds on the server.")
@Examples("loop all worlds:")
public class ExprWorlds extends SimpleExpression<Instance> {

	static {
		Skript.registerExpression(ExprWorlds.class, Instance.class, ExpressionType.SIMPLE,
			"[(all [[of] the]|the)] (instances|worlds)");
	}

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		return true;
	}

	@Override
	protected Instance[] get(Event event) {
		return MinecraftServer.getInstanceManager().getInstances().toArray(new Instance[0]);
	}

	@Override
	public boolean isSingle() {
		return false;
	}

	@Override
	public Class<? extends Instance> getReturnType() {
		return Instance.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "all worlds";
	}

}

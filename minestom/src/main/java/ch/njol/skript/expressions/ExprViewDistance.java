package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import net.minestom.server.entity.Player;
import org.jspecify.annotations.Nullable;

@Name("Client View Distance")
@Description("The render/view distance setting reported by a player's client.")
@Examples("send \"%view distance of player%\" to player")
public class ExprViewDistance extends SimplePropertyExpression<Player, Integer> {

	static {
		register(ExprViewDistance.class, Integer.class, "[client] view distance", "players");
	}

	@Override
	public @Nullable Integer convert(Player from) {
		return (int) from.getSettings().viewDistance();
	}

	@Override
	protected String getPropertyName() {
		return "view distance";
	}

	@Override
	public Class<? extends Integer> getReturnType() {
		return Integer.class;
	}

}

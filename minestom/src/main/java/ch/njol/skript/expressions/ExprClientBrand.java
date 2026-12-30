package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import com.github.hapily04.skriptminestom.util.ServerMetricsTracker;
import net.minestom.server.entity.Player;
import org.jspecify.annotations.Nullable;

@Name("Client Brand")
@Description("The client brand name reported by a player's Minecraft client (e.g. 'vanilla', 'fabric').")
@Examples("send \"%client brand of player%\" to console")
public class ExprClientBrand extends SimplePropertyExpression<Player, String> {

	static {
		register(ExprClientBrand.class, String.class, "client brand [name]", "players");
	}

	@Override
	public @Nullable String convert(Player from) {
		return ServerMetricsTracker.getClientBrand(from.getUuid());
	}

	@Override
	protected String getPropertyName() {
		return "client brand";
	}

	@Override
	public Class<? extends String> getReturnType() {
		return String.class;
	}

}

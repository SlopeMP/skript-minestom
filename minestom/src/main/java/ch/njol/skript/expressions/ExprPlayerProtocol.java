package ch.njol.skript.expressions;

import ch.njol.skript.expressions.base.SimplePropertyExpression;
import net.minestom.server.entity.Player;

public final class ExprPlayerProtocol extends SimplePropertyExpression<Player, Number> {
    static {
        register(ExprPlayerProtocol.class, Number.class, "[player ]protocol version", "players");
    }

    @Override public Number convert(Player player) { return player.getPlayerConnection().clientProtocol(); }
    @Override public Class<Number> getReturnType() { return Number.class; }
    @Override protected String getPropertyName() { return "protocol version"; }
}

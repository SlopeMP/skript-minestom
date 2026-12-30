package ch.njol.skript.expressions;

import ch.njol.skript.expressions.base.SimplePropertyExpression;
import net.minestom.server.entity.Player;

public final class ExprPlayerVersion extends SimplePropertyExpression<Player, String> {
    static {
        register(ExprPlayerVersion.class, String.class, "[player |client ]version", "players");
    }

    @Override public String convert(Player player) { return player.getPlayerConnection().clientVersion(); }
    @Override public Class<String> getReturnType() { return String.class; }
    @Override protected String getPropertyName() { return "version"; }
}

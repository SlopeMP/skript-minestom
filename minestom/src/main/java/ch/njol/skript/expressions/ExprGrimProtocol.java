package ch.njol.skript.expressions;

import ch.njol.skript.effects.EffGrim;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import net.minestom.server.entity.Player;

/** Lets a script check the simulation version independently of the ViaProxy handshake. */
public final class ExprGrimProtocol extends SimplePropertyExpression<Player, Number> {
    static {
        register(ExprGrimProtocol.class, Number.class, "grim protocol version", "players");
    }

    @Override
    public Number convert(Player player) {
        var tracked = EffGrim.tracked(player);
        return tracked == null ? null : tracked.getClientVersion().getProtocolVersion();
    }

    @Override public Class<Number> getReturnType() { return Number.class; }
    @Override protected String getPropertyName() { return "grim protocol version"; }
}

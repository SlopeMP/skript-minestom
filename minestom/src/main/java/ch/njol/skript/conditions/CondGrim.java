package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.effects.EffGrim;
import net.minestom.server.entity.Player;

public final class CondGrim extends PropertyCondition<Player> {
    static {
        register(CondGrim.class, "checked by grim", "players");
    }

    @Override
    public boolean check(Player player) {
        var grim = EffGrim.tracked(player);
        return grim != null && !grim.checksDisabled();
    }

    @Override protected String getPropertyName() { return "checked by grim"; }
}

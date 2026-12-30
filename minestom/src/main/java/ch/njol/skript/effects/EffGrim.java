package ch.njol.skript.effects;

import ac.grim.grimac.GrimAPI;
import ac.grim.grimac.player.GrimPlayer;
import ch.njol.skript.Skript;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import com.github.retrooper.packetevents.PacketEvents;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;

public final class EffGrim extends Effect {
    static {
        Skript.registerEffect(EffGrim.class, "start grim for %players%", "stop grim for %players%");
    }

    private Expression<Player> players;
    private boolean enable;

    public static GrimPlayer tracked(Player player) {
        var user = PacketEvents.getAPI().getPlayerManager().getUser(player);
        return user == null ? null : GrimAPI.INSTANCE.getPlayerDataManager().getPlayer(user);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean init(Expression<?>[] expressions, int pattern, Kleenean delayed, SkriptParser.ParseResult result) {
        players = (Expression<Player>) expressions[0];
        enable = pattern == 0;
        return true;
    }

    @Override
    protected void execute(Event event) {
        for (Player player : players.getArray(event)) {
            var grim = tracked(player);
            if (grim != null) grim.setScriptEnabled(enable);
        }
    }

    @Override
    public String toString(Event event, boolean debug) {
        return (enable ? "start" : "stop") + " grim for " + players.toString(event, debug);
    }
}

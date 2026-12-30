package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.util.Timespan;
import ch.njol.util.Kleenean;
import com.github.hapily04.skriptminestom.ban.BanManager;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Name("Ban / Unban / IP-Ban")
@Description("""
	Bans or unbans players (by profile/name or by IP address), persisting to Paper-compatible
	banned-players.json and banned-ips.json files in the server directory.""")
@Examples("""
	ban player due to "Griefing" for 7 days
	unban "Notch"
	IP-ban player due to "Alt account"
	ban "127.0.0.1" by IP
	IP-unban "127.0.0.1\"""")
public class EffBan extends Effect {

	static {
		Skript.registerEffect(EffBan.class,
			"ban %players/strings% [(by reason of|because [of]|on account of|due to) %-string%] [for %-timespan%]",
			"unban %players/strings%",
			"ban %players/strings% by IP [(by reason of|because [of]|on account of|due to) %-string%] [for %-timespan%]",
			"IP(-| )ban %players/strings% [(by reason of|because [of]|on account of|due to) %-string%] [for %-timespan%]",
			"unban %players/strings% by IP",
			"(IP(-| )unban|un(-| )IP(-| )ban) %players/strings%");
	}

	private Expression<?> targets;
	private @Nullable Expression<String> reason;
	private @Nullable Expression<Timespan> duration;
	private boolean ban;
	private boolean ipBan;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		targets = expressions[0];
		ban = matchedPattern == 0 || matchedPattern == 2 || matchedPattern == 3;
		ipBan = matchedPattern >= 2;
		if (ban) {
			reason = (Expression<String>) expressions[1];
			duration = (Expression<Timespan>) expressions[2];
		}
		return true;
	}

	@Override
	protected void execute(Event event) {
		String banReason = reason != null ? reason.getSingle(event) : null;
		Instant expires = null;
		if (duration != null) {
			Timespan ts = duration.getSingle(event);
			if (ts != null) {
				long millis = ts.get(ChronoUnit.MILLIS);
				if (millis > 0) expires = Instant.now().plusMillis(millis);
			}
		}

		for (Object target : targets.getArray(event)) {
			if (ipBan) {
				String ip = target instanceof Player player ? BanManager.extractIp(player) : String.valueOf(target);
				if (ban) BanManager.banIp(ip, banReason, expires, BanManager.DEFAULT_SOURCE);
				else BanManager.unbanIp(ip);
			} else {
				if (target instanceof Player player) {
					if (ban) BanManager.banPlayer(player, banReason, expires, BanManager.DEFAULT_SOURCE);
					else BanManager.unbanPlayer(player);
				} else if (target instanceof String name) {
					if (ban) BanManager.banPlayerTarget(name, banReason, expires, BanManager.DEFAULT_SOURCE);
					else BanManager.unbanPlayerTarget(name);
				}
			}
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return (ipBan ? "IP-" : "") + (ban ? "ban " : "unban ") + targets.toString(event, debug)
			+ (reason != null ? " due to " + reason.toString(event, debug) : "")
			+ (duration != null ? " for " + duration.toString(event, debug) : "");
	}

}

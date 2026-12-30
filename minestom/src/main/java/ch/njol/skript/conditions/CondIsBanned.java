package ch.njol.skript.conditions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Condition;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import com.github.hapily04.skriptminestom.ban.BanManager;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Is Banned / IP-Banned")
@Description("Checks whether a player, username, UUID, or IP address is banned or IP-banned.")
@Examples("""
	if player is banned:
	if "127.0.0.1" is IP-banned:""")
public class CondIsBanned extends Condition {

	static {
		Skript.registerCondition(CondIsBanned.class,
			"%players/strings% (is|are) [ip:IP(-| )]banned",
			"%players/strings% (isn't|is not|aren't|are not) [ip:IP(-| )]banned");
	}

	private Expression<?> targets;
	private boolean ip;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		targets = expressions[0];
		ip = parseResult.hasTag("ip");
		setNegated(matchedPattern == 1);
		return true;
	}

	@Override
	public boolean check(Event event) {
		return targets.check(event, target -> {
			if (ip) {
				String addr = target instanceof Player player ? BanManager.extractIp(player) : String.valueOf(target);
				return BanManager.getIpBan(addr) != null;
			}
			if (target instanceof Player player) {
				return BanManager.getPlayerBan(player.getUuid(), player.getUsername()) != null;
			}
			return BanManager.getPlayerBanTarget(String.valueOf(target)) != null;
		}, isNegated());
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return targets.toString(event, debug) + (isNegated() ? " is not " : " is ") + (ip ? "IP-" : "") + "banned";
	}

}

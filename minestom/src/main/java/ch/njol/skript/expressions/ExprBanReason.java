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
import com.github.hapily04.skriptminestom.ban.BanManager;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

@Name("Ban Reason")
@Description("Returns the active ban or IP-ban reason of a player, username, UUID, or IP address.")
@Examples("""
	send "%ban reason of "Steve"%" to console
	send "%IP ban reason of "127.0.0.1"%" to console""")
public class ExprBanReason extends SimpleExpression<String> {

	static {
		Skript.registerExpression(ExprBanReason.class, String.class, ExpressionType.PROPERTY,
			"[the] [ip:IP(-| )]ban reason of %players/strings%",
			"%players/strings%'[s] [ip:IP(-| )]ban reason");
	}

	private Expression<?> targets;
	private boolean ip;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		targets = expressions[0];
		ip = parseResult.hasTag("ip");
		return true;
	}

	@Override
	protected String[] get(Event event) {
		List<String> reasons = new ArrayList<>();
		for (Object target : targets.getArray(event)) {
			if (ip) {
				String addr = target instanceof Player player ? BanManager.extractIp(player) : String.valueOf(target);
				BanManager.IpBanEntry entry = BanManager.getIpBan(addr);
				if (entry != null) reasons.add(entry.reason());
			} else {
				BanManager.PlayerBanEntry entry = target instanceof Player player
					? BanManager.getPlayerBan(player.getUuid(), player.getUsername())
					: BanManager.getPlayerBanTarget(String.valueOf(target));
				if (entry != null) reasons.add(entry.reason());
			}
		}
		return reasons.toArray(new String[0]);
	}

	@Override
	public boolean isSingle() {
		return targets.isSingle();
	}

	@Override
	public Class<? extends String> getReturnType() {
		return String.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return (ip ? "IP ban reason of " : "ban reason of ") + targets.toString(event, debug);
	}

}

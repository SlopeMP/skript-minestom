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
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Banned Players / IPs")
@Description("Returns all currently banned player names or banned IP addresses.")
@Examples("""
	send "%all banned players%" to console
	send "%all banned ips%" to console""")
public class ExprBannedList extends SimpleExpression<String> {

	static {
		Skript.registerExpression(ExprBannedList.class, String.class, ExpressionType.SIMPLE,
			"[(all [[of] the]|the)] banned (players|1:ip[s])");
	}

	private boolean ips;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		ips = parseResult.mark == 1;
		return true;
	}

	@Override
	protected String[] get(Event event) {
		if (ips) {
			return BanManager.getIpBans().stream().map(BanManager.IpBanEntry::ip).toArray(String[]::new);
		}
		return BanManager.getPlayerBans().stream().map(BanManager.PlayerBanEntry::name).toArray(String[]::new);
	}

	@Override
	public boolean isSingle() {
		return false;
	}

	@Override
	public Class<? extends String> getReturnType() {
		return String.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return ips ? "all banned ips" : "all banned players";
	}

}

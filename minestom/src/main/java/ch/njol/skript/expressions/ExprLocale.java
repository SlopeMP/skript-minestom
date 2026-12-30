package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import net.minestom.server.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

@Name("Player Locale")
@Description("The client language/locale of a player (e.g. 'en_US').")
@Examples("send \"%locale of player%\" to player")
public class ExprLocale extends SimplePropertyExpression<Player, String> {

	static {
		register(ExprLocale.class, String.class, "(locale|language)", "players");
	}

	@Override
	public @Nullable String convert(Player from) {
		Locale locale = from.getLocale();
		return locale == null ? null : locale.toString();
	}

	@Override
	protected String getPropertyName() {
		return "locale";
	}

	@Override
	public Class<? extends String> getReturnType() {
		return String.class;
	}

}

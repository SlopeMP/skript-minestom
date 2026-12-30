package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.LivingEntity;

@Name("Is Invulnerable / Vulnerable")
@Description("Checks whether a living entity is invulnerable (invincible) or vulnerable.")
@Examples("""
	if player is invulnerable:
	if player is vulnerable:""")
public class CondIsInvulnerable extends PropertyCondition<LivingEntity> {

	static {
		register(CondIsInvulnerable.class, "(invulnerable|invincible|1:vulnerable)", "livingentities");
	}

	private boolean checkVulnerable;

	@Override
	public boolean init(Expression<?>[] exprs, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		checkVulnerable = parseResult.mark == 1;
		return super.init(exprs, matchedPattern, isDelayed, parseResult);
	}

	@Override
	public boolean check(LivingEntity entity) {
		return checkVulnerable != entity.isInvulnerable();
	}

	@Override
	protected String getPropertyName() {
		return checkVulnerable ? "vulnerable" : "invulnerable";
	}

}

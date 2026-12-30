package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.Entity;

@Name("Is Invisible / Visible")
@Description("Checks whether an entity is invisible or visible.")
@Examples("""
	if player is invisible:
	if {_mob} is visible:""")
public class CondIsInvisible extends PropertyCondition<Entity> {

	static {
		register(CondIsInvisible.class, "(invisible|1:visible)", "entities");
	}

	private boolean checkVisible;

	@Override
	public boolean init(Expression<?>[] exprs, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		checkVisible = parseResult.mark == 1;
		return super.init(exprs, matchedPattern, isDelayed, parseResult);
	}

	@Override
	public boolean check(Entity entity) {
		return checkVisible != entity.isInvisible();
	}

	@Override
	protected String getPropertyName() {
		return checkVisible ? "visible" : "invisible";
	}

}

package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.metadata.LivingEntityMeta;
import net.minestom.server.item.Material;

@Name("Is Blocking / Using Item")
@Description("Checks whether a living entity is currently blocking with a shield or actively using an item.")
@Examples("""
	if player is blocking:
	if player is using an item:""")
public class CondIsBlocking extends PropertyCondition<LivingEntity> {

	static {
		register(CondIsBlocking.class, "(blocking|1:using [an] item)", "livingentities");
	}

	private boolean anyItem;

	@Override
	public boolean init(Expression<?>[] exprs, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		anyItem = parseResult.mark == 1;
		return super.init(exprs, matchedPattern, isDelayed, parseResult);
	}

	@Override
	public boolean check(LivingEntity entity) {
		if (!(entity.getEntityMeta() instanceof LivingEntityMeta meta) || !meta.isHandActive()) return false;
		if (anyItem) return true;
		return entity.getItemInHand(meta.getActiveHand()).material() == Material.SHIELD;
	}

	@Override
	protected String getPropertyName() {
		return anyItem ? "using an item" : "blocking";
	}

}

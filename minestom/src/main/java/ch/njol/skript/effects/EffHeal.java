package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.attribute.Attribute;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Heal")
@Description("Heals the given living entities to their maximum health, or by a specified amount.")
@Examples("""
	heal all players
	heal player by 4
	heal player by 2 hearts""")
public class EffHeal extends Effect {

	static {
		Skript.registerEffect(EffHeal.class, "heal %livingentities% [by %-number% [hearts:heart[s]]]");
	}

	private Expression<LivingEntity> entities;
	private @Nullable Expression<Number> amount;
	private boolean hearts;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		entities = (Expression<LivingEntity>) expressions[0];
		amount = (Expression<Number>) expressions[1];
		hearts = parseResult.hasTag("hearts");
		return true;
	}

	@Override
	protected void execute(Event event) {
		if (amount == null) {
			for (LivingEntity entity : entities.getArray(event)) {
				entity.heal();
			}
			return;
		}
		Number delta = amount.getSingle(event);
		if (delta == null) return;
		float heal = delta.floatValue() * (hearts ? 2f : 1f);
		for (LivingEntity entity : entities.getArray(event)) {
			float maxHealth = (float) entity.getAttributeValue(Attribute.MAX_HEALTH);
			entity.setHealth(Math.min(maxHealth, Math.max(0f, entity.getHealth() + heal)));
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "heal " + entities.toString(event, debug)
			+ (amount != null ? " by " + amount.toString(event, debug) + (hearts ? " hearts" : "") : "");
	}

}

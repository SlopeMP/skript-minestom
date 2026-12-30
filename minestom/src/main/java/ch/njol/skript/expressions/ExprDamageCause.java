package ch.njol.skript.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.EventValueExpression;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.util.DamageCause;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

@Name("Damage Cause")
@Description("The damage cause of a damage or death event, or the last damage cause of a living entity.")
@Examples("""
	on damage:
		if damage cause is fall:
			cancel event
	send "%last damage cause of player%" to player""")
public class ExprDamageCause extends SimpleExpression<DamageCause> {

	static {
		Skript.registerExpression(ExprDamageCause.class, DamageCause.class, ExpressionType.SIMPLE,
			"[the] damage (cause|type)",
			"[the] last damage (cause|type) of %livingentities%",
			"%livingentities%'[s] last damage (cause|type)");
	}

	private @Nullable EventValueExpression<DamageCause> eventValue;
	private @Nullable Expression<LivingEntity> entities;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		if (matchedPattern == 0) {
			eventValue = new EventValueExpression<>(DamageCause.class, "damage-cause", null, false);
			return eventValue.init();
		}
		entities = (Expression<LivingEntity>) expressions[0];
		return true;
	}

	@Override
	protected DamageCause[] get(Event event) {
		if (eventValue != null) {
			return eventValue.getArray(event);
		}
		assert entities != null;
		List<DamageCause> causes = new ArrayList<>();
		for (LivingEntity entity : entities.getArray(event)) {
			Damage last = entity.getLastDamageSource();
			if (last != null) causes.add(DamageCause.of(last.getType()));
		}
		return causes.toArray(new DamageCause[0]);
	}

	@Override
	public boolean isSingle() {
		return eventValue != null || (entities != null && entities.isSingle());
	}

	@Override
	public Class<? extends DamageCause> getReturnType() {
		return DamageCause.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		if (eventValue != null) return "the damage cause";
		return "last damage cause of " + (entities != null ? entities.toString(event, debug) : "");
	}

}

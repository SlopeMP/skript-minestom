package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import org.jspecify.annotations.Nullable;

@Name("Last Damage")
@Description("The last damage amount taken by a living entity.")
@Examples("send \"%last damage of player%\" to console")
public class ExprLastDamage extends SimplePropertyExpression<LivingEntity, Number> {

	static {
		register(ExprLastDamage.class, Number.class, "last damage [amount]", "livingentities");
	}

	@Override
	public @Nullable Number convert(LivingEntity from) {
		Damage last = from.getLastDamageSource();
		return last != null ? last.getAmount() : null;
	}

	@Override
	protected String getPropertyName() {
		return "last damage";
	}

	@Override
	public Class<? extends Number> getReturnType() {
		return Number.class;
	}

}

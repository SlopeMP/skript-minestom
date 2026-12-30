package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import org.jspecify.annotations.Nullable;

@Name("Last Attacker")
@Description("The last entity that damaged a living entity.")
@Examples("send \"%last attacker of player%\" to console")
public class ExprLastAttacker extends SimplePropertyExpression<LivingEntity, Entity> {

	static {
		register(ExprLastAttacker.class, Entity.class, "last (attacker|damager)", "livingentities");
	}

	@Override
	public @Nullable Entity convert(LivingEntity from) {
		Damage last = from.getLastDamageSource();
		if (last == null) return null;
		return last.getAttacker() != null ? last.getAttacker() : last.getSource();
	}

	@Override
	protected String getPropertyName() {
		return "last attacker";
	}

	@Override
	public Class<? extends Entity> getReturnType() {
		return Entity.class;
	}

}

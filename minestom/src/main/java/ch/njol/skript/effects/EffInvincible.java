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
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Make Invulnerable")
@Description("Makes living entities invulnerable (invincible) or vulnerable.")
@Examples("""
	make player invulnerable
	make player vulnerable""")
public class EffInvincible extends Effect {

	static {
		Skript.registerEffect(EffInvincible.class,
			"make %livingentities% (invulnerable|invincible|vulnerable:vulnerable)");
	}

	private Expression<LivingEntity> entities;
	private boolean invulnerable;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		entities = (Expression<LivingEntity>) expressions[0];
		invulnerable = !parseResult.hasTag("vulnerable");
		return true;
	}

	@Override
	protected void execute(Event event) {
		for (LivingEntity entity : entities.getArray(event)) {
			entity.setInvulnerable(invulnerable);
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "make " + entities.toString(event, debug) + (invulnerable ? " invulnerable" : " vulnerable");
	}

}

package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.util.Timespan;
import ch.njol.util.Kleenean;
import com.github.hapily04.skriptminestom.util.NumberUtils;
import net.minestom.server.entity.LivingEntity;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Ignite / Extinguish")
@Description("Lights living entities on fire for an optional duration (default 5 seconds), or extinguishes them.")
@Examples("""
	ignite player for 10 seconds
	set target on fire
	extinguish player""")
public class EffIgnite extends Effect {

	private static final int DEFAULT_FIRE_TICKS = 100;

	static {
		Skript.registerEffect(EffIgnite.class,
			"(ignite|set fire to) %livingentities% [for %-timespan%]",
			"set %livingentities% on fire [for %-timespan%]",
			"extinguish %livingentities%");
	}

	private Expression<LivingEntity> entities;
	private @Nullable Expression<Timespan> duration;
	private boolean extinguish;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		entities = (Expression<LivingEntity>) expressions[0];
		extinguish = matchedPattern == 2;
		if (!extinguish) {
			duration = (Expression<Timespan>) expressions[1];
		}
		return true;
	}

	@Override
	protected void execute(Event event) {
		int ticks = 0;
		if (!extinguish) {
			if (duration == null) {
				ticks = DEFAULT_FIRE_TICKS;
			} else {
				Timespan ts = duration.getSingle(event);
				if (ts == null) return;
				ticks = (int) Math.max(0, NumberUtils.ticksFrom(ts));
			}
		}
		for (LivingEntity entity : entities.getArray(event)) {
			entity.setFireTicks(ticks);
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		if (extinguish) return "extinguish " + entities.toString(event, debug);
		return "ignite " + entities.toString(event, debug) + (duration != null ? " for " + duration.toString(event, debug) : "");
	}

}

package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.util.Direction;
import ch.njol.util.Kleenean;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.timer.TaskSchedule;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Lightning")
@Description("Strikes lightning (or a cosmetic lightning effect) at the given positions.")
@Examples("""
	strike lightning at player
	strike lightning effect at player's position in player's instance""")
public class EffLightning extends Effect {

	static {
		Skript.registerEffect(EffLightning.class,
			"(create|strike) lightning [:effect] %directions% %points% [in [(world|instance)] %-instance%]");
	}

	private Expression<Point> points;
	private @Nullable Expression<Instance> instance;
	private boolean effectOnly;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		effectOnly = parseResult.hasTag("effect");
		points = Direction.combine((Expression<? extends Direction>) expressions[0], (Expression<? extends Point>) expressions[1]);
		instance = (Expression<Instance>) expressions[2];
		return true;
	}

	@Override
	protected void execute(Event event) {
		Instance targetInstance = instance != null ? instance.getSingle(event) : null;
		if (targetInstance == null) {
			var all = MinecraftServer.getInstanceManager().getInstances();
			if (all.isEmpty()) return;
			targetInstance = all.iterator().next();
		}
		for (Point point : points.getArray(event)) {
			Pos pos = Pos.fromPoint(point);
			Entity bolt = new Entity(EntityType.LIGHTNING_BOLT);
			bolt.setNoGravity(true);
			bolt.setInstance(targetInstance, pos);
			MinecraftServer.getSchedulerManager().scheduleTask(bolt::remove, TaskSchedule.tick(20), TaskSchedule.stop());
			if (!effectOnly) {
				for (Entity nearby : targetInstance.getNearbyEntities(pos, 3.0)) {
					if (nearby instanceof LivingEntity living) {
						living.damage(new Damage(DamageType.LIGHTNING_BOLT, bolt, bolt, pos, 5.0f));
						living.setFireTicks(Math.max(living.getFireTicks(), 160));
					}
				}
			}
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "strike lightning" + (effectOnly ? " effect " : " ") + points.toString(event, debug)
			+ (instance != null ? " in " + instance.toString(event, debug) : "");
	}

}

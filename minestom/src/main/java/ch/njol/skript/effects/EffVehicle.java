package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.Entity;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.List;

@Name("Vehicle / Mount / Dismount")
@Description("Makes entities mount/ride another entity, dismount their current vehicle, or ejects passengers from an entity.")
@Examples("""
	make player ride {_horse}
	make player dismount
	eject all passengers of {_boat}""")
public class EffVehicle extends Effect {

	static {
		Skript.registerEffect(EffVehicle.class,
			"(make|force) %entities% [to] (ride|mount) %entity%",
			"(make|force) %entities% [to] (dismount|unmount|eject)",
			"eject [all] passenger[s] (of|from) %entities%");
	}

	private int mode; // 0 = mount, 1 = dismount, 2 = eject passengers
	private Expression<Entity> entities;
	private @Nullable Expression<Entity> vehicle;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		mode = matchedPattern;
		entities = (Expression<Entity>) expressions[0];
		if (mode == 0) {
			vehicle = (Expression<Entity>) expressions[1];
		}
		return true;
	}

	@Override
	protected void execute(Event event) {
		switch (mode) {
			case 0 -> {
				assert vehicle != null;
				Entity target = vehicle.getSingle(event);
				if (target == null) return;
				for (Entity passenger : entities.getArray(event)) {
					if (passenger.equals(target)) continue;
					target.addPassenger(passenger);
				}
			}
			case 1 -> {
				for (Entity passenger : entities.getArray(event)) {
					Entity current = passenger.getVehicle();
					if (current != null) current.removePassenger(passenger);
				}
			}
			case 2 -> {
				for (Entity target : entities.getArray(event)) {
					for (Entity passenger : List.copyOf(target.getPassengers())) {
						target.removePassenger(passenger);
					}
				}
			}
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return switch (mode) {
			case 0 -> "make " + entities.toString(event, debug) + " ride " + (vehicle != null ? vehicle.toString(event, debug) : "");
			case 1 -> "make " + entities.toString(event, debug) + " dismount";
			default -> "eject passengers of " + entities.toString(event, debug);
		};
	}

}

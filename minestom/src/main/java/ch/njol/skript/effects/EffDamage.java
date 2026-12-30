package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.util.DamageCause;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.registry.RegistryKey;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Damage")
@Description("""
	Damages living entities by a specified amount of health points (or hearts if 'hearts' is specified).
	Optionally specify a damage cause and/or attacking entity.""")
@Examples("""
	damage player by 5
	damage player by 2 hearts
	damage target by 4 with damage cause magic
	make player damage {_mob} by 6""")
public class EffDamage extends Effect {

	static {
		Skript.registerEffect(EffDamage.class,
			"(damage|hurt) %livingentities% by %number% [hearts:heart[s]] [(using|with) [damage] (cause|type) %-damagecause%] [(by|from) %-entity%]",
			"make %entity% (damage|hurt) %livingentities% by %number% [hearts:heart[s]] [(using|with) [damage] (cause|type) %-damagecause%]");
	}

	private Expression<LivingEntity> victims;
	private Expression<Number> amount;
	private @Nullable Expression<DamageCause> cause;
	private @Nullable Expression<Entity> attacker;
	private boolean hearts;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		hearts = parseResult.hasTag("hearts");
		if (matchedPattern == 0) {
			victims = (Expression<LivingEntity>) expressions[0];
			amount = (Expression<Number>) expressions[1];
			cause = (Expression<DamageCause>) expressions[2];
			attacker = (Expression<Entity>) expressions[3];
		} else {
			attacker = (Expression<Entity>) expressions[0];
			victims = (Expression<LivingEntity>) expressions[1];
			amount = (Expression<Number>) expressions[2];
			cause = (Expression<DamageCause>) expressions[3];
		}
		return true;
	}

	@Override
	protected void execute(Event event) {
		Number rawAmount = amount.getSingle(event);
		if (rawAmount == null) return;
		float damageAmount = rawAmount.floatValue() * (hearts ? 2f : 1f);
		if (damageAmount < 0f) return;

		Entity source = attacker != null ? attacker.getSingle(event) : null;
		DamageCause damageCause = cause != null ? cause.getSingle(event) : null;
		RegistryKey<DamageType> typeKey;
		if (damageCause != null) {
			typeKey = damageCause.getKey();
		} else if (source instanceof Player) {
			typeKey = DamageType.PLAYER_ATTACK;
		} else if (source != null) {
			typeKey = DamageType.MOB_ATTACK;
		} else {
			typeKey = DamageType.GENERIC;
		}

		for (LivingEntity victim : victims.getArray(event)) {
			Damage damage = new Damage(typeKey, source, source, source != null ? source.getPosition() : null, damageAmount);
			victim.damage(damage);
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "damage " + victims.toString(event, debug) + " by " + amount.toString(event, debug)
			+ (hearts ? " hearts" : "")
			+ (cause != null ? " with " + cause.toString(event, debug) : "")
			+ (attacker != null ? " from " + attacker.toString(event, debug) : "");
	}

}

package ch.njol.skript.sections;

import ch.njol.skript.Skript;
import ch.njol.skript.config.SectionNode;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ReturnHandler;
import ch.njol.skript.lang.ReturnableTrigger;
import ch.njol.skript.lang.Section;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.TriggerItem;
import ch.njol.skript.variables.Variables;
import ch.njol.util.Kleenean;
import com.github.hapily04.skriptminestom.luckperms.SkriptContextRegistry;
import com.github.hapily04.skriptminestom.luckperms.SkriptContextRegistry.LuckPermsContextEvent;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.Arrays;
import java.util.List;

@Name("Register LuckPerms Context")
@Description("""
	Registers a custom LuckPerms context calculator using a section that returns one or more string values for the player.
	Re-registering the same key replaces the previous calculator. Use 'refresh player's contexts' whenever underlying state changes.""")
@Examples("""
	on load:
		register luckperms context "arena" with potential values "lobby", "duels":
			return {arena::%uuid of player%}""")
public class SecLuckPermsContext extends Section implements ReturnHandler<String> {

	static {
		SkriptContextRegistry.init();
		Skript.registerSection(SecLuckPermsContext.class,
			"register [luckperms] context %string% [with potential values %strings%]");
	}

	private Expression<String> key;
	private @Nullable Expression<String> potentialValues;
	private ReturnableTrigger<String> trigger;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(
		Expression<?>[] expressions,
		int matchedPattern,
		Kleenean isDelayed,
		SkriptParser.ParseResult parseResult,
		SectionNode sectionNode,
		List<TriggerItem> triggerItems
	) {
		this.key = (Expression<String>) expressions[0];
		this.potentialValues = (Expression<String>) expressions[1];
		this.trigger = loadReturnableSectionCode(sectionNode, "luckperms context", new Class[]{LuckPermsContextEvent.class});
		return true;
	}

	@Override
	protected @Nullable TriggerItem walk(Event event) {
		String resolvedKey = key.getSingle(event);
		if (resolvedKey != null) {
			List<String> potentials = potentialValues == null ? List.of() : Arrays.asList(potentialValues.getArray(event));
			SkriptContextRegistry.register(resolvedKey, potentials, player -> {
				LuckPermsContextEvent contextEvent = new LuckPermsContextEvent(player);
				try {
					TriggerItem.walk(trigger, contextEvent);
					return contextEvent.getReturnValues();
				} finally {
					Variables.removeLocals(contextEvent);
				}
			});
		}
		return super.walk(event, false);
	}

	@Override
	public void returnValues(Event event, Expression<? extends String> value) {
		((LuckPermsContextEvent) event).setReturnValues(Arrays.asList(value.getArray(event)));
	}

	@Override
	public boolean isSingleReturnValue() {
		return false;
	}

	@Override
	public Class<? extends String> returnValueType() {
		return String.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "register luckperms context " + key.toString(event, debug)
			+ (potentialValues != null ? " with potential values " + potentialValues.toString(event, debug) : "");
	}

}

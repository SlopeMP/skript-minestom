package ch.njol.skript.structures;

import ch.njol.skript.Skript;
import ch.njol.skript.config.SectionNode;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.ReturnHandler;
import ch.njol.skript.lang.ReturnableTrigger;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.TriggerItem;
import ch.njol.skript.lang.parser.ParserInstance;
import ch.njol.skript.lang.util.SimpleEvent;
import ch.njol.skript.variables.Variables;
import com.github.hapily04.skriptminestom.luckperms.SkriptContextRegistry;
import com.github.hapily04.skriptminestom.luckperms.SkriptContextRegistry.LuckPermsContextEvent;
import net.luckperms.api.context.Context;
import net.luckperms.api.context.ContextCalculator;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.eclipse.jdt.annotation.Nullable;
import org.skriptlang.skript.lang.entry.EntryContainer;
import org.skriptlang.skript.lang.entry.EntryValidator;
import org.skriptlang.skript.lang.entry.util.ExpressionEntryData;
import org.skriptlang.skript.lang.entry.util.ExpressionOrSectionEntryData;
import org.skriptlang.skript.lang.structure.Structure;

import java.util.Arrays;
import java.util.List;

@Name("LuckPerms Context")
@Description("""
	Defines a custom LuckPerms context calculator for players.
	Automatically unregisters when the script is unloaded or reloaded.
	Use 'refresh player's contexts' whenever the underlying state changes.""")
@Examples("""
	luckperms context "arena":
		potential values: "lobby", "duels"
		calculate:
			return {arena::%uuid of player%}""")
public class StructLuckPermsContext extends Structure {

	private static final EntryValidator VALIDATOR = EntryValidator.builder()
		.addEntryData(new ExpressionEntryData<>("potential values", null, true, String.class))
		.addEntryData(new ExpressionOrSectionEntryData<>("calculate", null, null, false, String.class))
		.build();

	private static final ReturnHandler<String> RETURN_HANDLER = new ReturnHandler<>() {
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
	};

	private static final class LoadContextEvent extends Event {
		@Override
		public HandlerList getHandlers() {
			return null;
		}
	}

	static {
		SkriptContextRegistry.init();
		Skript.registerStructure(StructLuckPermsContext.class, VALIDATOR, "luckperms context <.+>");
	}

	private String key;
	private @Nullable Expression<String> potentialValues;
	private @Nullable Expression<? extends String> calculateExpr;
	private @Nullable ReturnableTrigger<String> calculateTrigger;
	private @Nullable ContextCalculator<Player> registered;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult, @Nullable EntryContainer entryContainer) {
		String raw = parseResult.regexes.getFirst().group().trim();
		if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
			raw = raw.substring(1, raw.length() - 1);
		}
		key = raw.trim().toLowerCase(java.util.Locale.ROOT);
		if (!Context.isValidKey(key)) {
			Skript.error("'" + key + "' is not a valid LuckPerms context key.");
			return false;
		}
		if (entryContainer == null) {
			Skript.error("A luckperms context structure needs a 'calculate' entry.");
			return false;
		}

		ParserInstance parser = getParser();
		potentialValues = entryContainer.getOptional("potential values", Expression.class, false);

		parser.setCurrentEvent("luckperms context", LuckPermsContextEvent.class);
		try {
			ExpressionOrSectionEntryData.ExpressionOrSection<String> calculateEntry =
				entryContainer.getOptional("calculate", ExpressionOrSectionEntryData.ExpressionOrSection.class, false);
			if (calculateEntry == null) {
				Skript.error("A luckperms context structure needs a 'calculate' entry.");
				return false;
			}
			SectionNode section = calculateEntry.section();
			if (section != null) {
				calculateTrigger = RETURN_HANDLER.loadReturnableTrigger(section, "luckperms context", new SimpleEvent());
			} else {
				calculateExpr = calculateEntry.expression();
			}
		} finally {
			parser.deleteCurrentEvent();
		}

		return calculateTrigger != null || calculateExpr != null;
	}

	@Override
	public boolean load() {
		List<String> potentials = potentialValues == null
			? List.of()
			: Arrays.asList(potentialValues.getArray(new LoadContextEvent()));
		registered = SkriptContextRegistry.register(key, potentials, player -> {
			LuckPermsContextEvent contextEvent = new LuckPermsContextEvent(player);
			try {
				if (calculateTrigger != null) {
					TriggerItem.walk(calculateTrigger, contextEvent);
					return contextEvent.getReturnValues();
				}
				if (calculateExpr != null) {
					return Arrays.asList(calculateExpr.getArray(contextEvent));
				}
				return List.of();
			} finally {
				Variables.removeLocals(contextEvent);
			}
		});
		return true;
	}

	@Override
	public void unload() {
		SkriptContextRegistry.unregister(key, registered);
		registered = null;
	}

	@Override
	public Priority getPriority() {
		return new Priority(400);
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "luckperms context \"" + key + "\"";
	}

}

package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.PlayerInputWrapper;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import net.minestom.server.event.player.PlayerInputEvent;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Toggle Sneak")
@Description("Called when a player starts or stops sneaking/crouching.")
@Examples("""
	on sneak toggle:
		send "Sneaking: %player's sneaking state%" to player
	on start sneaking:
		send "You started sneaking" to player""")
public class EvtToggleSneak extends SkriptEvent {

	static {
		Skript.registerEvent("Toggle Sneak", EvtToggleSneak.class, PlayerInputWrapper.class,
			"[player] (sneak|crouch)[ing] toggle [1:on|2:off]",
			"[player] (1:start|2:stop) (sneak|crouch)[ing]");
	}

	private boolean start = true;
	private boolean stop = true;

	@Override
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult) {
		if (parseResult.mark == 1) stop = false;
		if (parseResult.mark == 2) start = false;
		return true;
	}

	@Override
	public boolean check(Event event) {
		if (!(event instanceof PlayerInputWrapper wrapper)) return false;
		PlayerInputEvent input = wrapper.getEvent();
		if (start && input.hasPressedShiftKey()) return true;
		return stop && input.hasReleasedShiftKey();
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		if (start && !stop) return "player sneak toggle on";
		if (!start && stop) return "player sneak toggle off";
		return "player sneak toggle";
	}

}

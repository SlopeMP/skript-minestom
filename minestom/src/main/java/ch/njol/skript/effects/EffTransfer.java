package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.Player;
import net.minestom.server.event.EventDispatcher;
import net.minestom.server.event.player.OutgoingTransferEvent;
import net.minestom.server.network.packet.server.common.TransferPacket;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Transfer Player")
@Description("Transfers players to another Minecraft server host and port (default 25565).")
@Examples("""
	transfer player to "play.example.com"
	transfer player to "127.0.0.1" on port 25566""")
public class EffTransfer extends Effect {

	static {
		Skript.registerEffect(EffTransfer.class,
			"transfer %players% to %string% [(on|at) port %-integer%]");
	}

	private Expression<Player> players;
	private Expression<String> host;
	private @Nullable Expression<Integer> port;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		players = (Expression<Player>) expressions[0];
		host = (Expression<String>) expressions[1];
		port = (Expression<Integer>) expressions[2];
		return true;
	}

	@Override
	protected void execute(Event event) {
		String targetHost = host.getSingle(event);
		if (targetHost == null || targetHost.isBlank()) return;
		int targetPort = 25565;
		if (port != null) {
			Integer p = port.getSingle(event);
			if (p != null) targetPort = p;
		}
		for (Player player : players.getArray(event)) {
			OutgoingTransferEvent transferEvent = new OutgoingTransferEvent(player, targetHost, targetPort);
			EventDispatcher.callCancellable(transferEvent, () ->
				player.sendPacket(new TransferPacket(transferEvent.getHost(), transferEvent.getPort(), transferEvent.getProperties())));
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "transfer " + players.toString(event, debug) + " to " + host.toString(event, debug)
			+ (port != null ? " on port " + port.toString(event, debug) : "");
	}

}

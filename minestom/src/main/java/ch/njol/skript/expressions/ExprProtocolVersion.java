package ch.njol.skript.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.ServerListPingWrapper;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.parser.ParserInstance;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import ch.njol.util.coll.CollectionUtils;
import net.minestom.server.MinecraftServer;
import net.minestom.server.event.server.ServerListPingEvent;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.server.ping.Status;
import org.bukkit.event.Event;
import org.jspecify.annotations.Nullable;


@Name("Protocol Version")
@Description("The client or server version during a server list ping.")
@Examples("broadcast \"Version: %motd protocol version%\"")
public class ExprProtocolVersion extends SimpleExpression<Object> {

	static {
		Skript.registerExpression(ExprProtocolVersion.class, Object.class, ExpressionType.PROPERTY,
			"motd [(player:player's)] [:protocol] version");
	}

	private boolean player;
	private boolean protocol;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		player = parseResult.hasTag("player");
		protocol = parseResult.hasTag("protocol");

		return verifyMOTDEvent(getParser(), "protocol version");
	}

	@Override
	protected @Nullable Object[] get(Event event) {
        ServerListPingEvent ping = ((ServerListPingWrapper) event).getEvent();
        if (player) {
            PlayerConnection connection = ping.getConnection();
            if (connection == null) return null;
            return protocol ? new Integer[]{connection.clientProtocol()} : new String[]{connection.clientVersion()};
        }
        var info = ping.getStatus().versionInfo();
        return protocol ? new Integer[]{info.protocolVersion()} : new String[]{info.name()};
	}

	@Override
	public @org.eclipse.jdt.annotation.Nullable Class<?>[] acceptChange(Changer.ChangeMode mode) {
		if (!player && (mode == Changer.ChangeMode.SET || mode == Changer.ChangeMode.RESET)) return CollectionUtils.array(getExpectedType());
		return null;
	}

	@Override
	public void change(Event event, @Nullable @org.eclipse.jdt.annotation.Nullable Object[] delta, Changer.ChangeMode mode) {
		Object o = delta == null ? null : delta[0];
		ServerListPingEvent e = ((ServerListPingWrapper) event).getEvent();
		Status oldStatus = e.getStatus();
		Status.VersionInfo versionInfo = oldStatus.versionInfo();
		String versionName = versionInfo.name();
		int protocolVersion = versionInfo.protocolVersion();
		if (mode == Changer.ChangeMode.RESET) {
			if (protocol) protocolVersion = MinecraftServer.PROTOCOL_VERSION;
			else versionName = MinecraftServer.VERSION_NAME;
		} else {
			if (o == null) return;
			if (protocol) protocolVersion = ((Number) o).intValue();
			else versionName = (String) o;
		}
		Status newStatus = Status.builder(oldStatus)
			.versionInfo(new Status.VersionInfo(versionName, protocolVersion))
			.build();
		e.setStatus(newStatus);
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<?> getReturnType() {
		return getExpectedType();
	}

	@Override
	public String toString(@org.eclipse.jdt.annotation.Nullable Event event, boolean debug) {
        return "motd " + (player ? "player's " : "") + (protocol ? "protocol " : "") + "version";
	}

	private Class<?> getExpectedType() {
		if (protocol) return Integer.class;
		return String.class;
	}

	static boolean verifyMOTDEvent(ParserInstance parser, String elementName) {
		if (!parser.isCurrentEvent(ServerListPingWrapper.class)) {
			Skript.error("Cannot use 'motd " + elementName + "' element outside of the server list ping event!");
			return false;
		}
		return true;
	}

}

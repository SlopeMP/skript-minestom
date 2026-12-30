package ch.njol.skript.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import ch.njol.util.coll.CollectionUtils;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.BinaryTagTypes;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import net.kyori.adventure.nbt.StringBinaryTag;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

@Name("Sign Line")
@Description("Gets or sets a line (1 to 4) of a sign block at a position in an instance.")
@Examples("""
	set line 1 of sign at location(0, 40, 0) in player's world to "Welcome!"
	send "%line 1 of sign at location(0, 40, 0) in player's world%" to player""")
public class ExprSignLine extends SimpleExpression<String> {

	static {
		Skript.registerExpression(ExprSignLine.class, String.class, ExpressionType.COMBINED,
			"[the] line %integer% of [the] [back:back [side] of] sign [at] %point% [in [(world|instance)] %-instance%]");
	}

	private Expression<Integer> line;
	private Expression<Point> point;
	private @Nullable Expression<Instance> instance;
	private boolean backSide;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		line = (Expression<Integer>) expressions[0];
		point = (Expression<Point>) expressions[1];
		instance = (Expression<Instance>) expressions[2];
		backSide = parseResult.hasTag("back");
		return true;
	}

	@Override
	protected String[] get(Event event) {
		Integer lineNum = line.getSingle(event);
		Point pos = point.getSingle(event);
		Instance inst = resolveInstance(event);
		if (lineNum == null || pos == null || inst == null || lineNum < 1 || lineNum > 4) return new String[0];
		Block block = inst.getBlock(pos);
		CompoundBinaryTag nbt = block.nbt();
		if (nbt == null) return new String[]{""};
		CompoundBinaryTag side = nbt.getCompound(backSide ? "back_text" : "front_text");
		ListBinaryTag messages = side.getList("messages", BinaryTagTypes.STRING);
		int idx = lineNum - 1;
		if (idx >= messages.size()) return new String[]{""};
		return new String[]{messages.getString(idx)};
	}

	@Override
	public Class<?> @Nullable [] acceptChange(Changer.ChangeMode mode) {
		return switch (mode) {
			case SET, DELETE, RESET -> CollectionUtils.array(String.class);
			default -> null;
		};
	}

	@Override
	public void change(Event event, @Nullable Object[] delta, Changer.ChangeMode mode) {
		Integer lineNum = line.getSingle(event);
		Point pos = point.getSingle(event);
		Instance inst = resolveInstance(event);
		if (lineNum == null || pos == null || inst == null || lineNum < 1 || lineNum > 4) return;
		String text = (mode == Changer.ChangeMode.SET && delta != null && delta.length > 0 && delta[0] != null)
			? delta[0].toString()
			: "";

		Block block = inst.getBlock(pos);
		CompoundBinaryTag nbt = block.nbt();
		if (nbt == null) nbt = CompoundBinaryTag.empty();
		String sideKey = backSide ? "back_text" : "front_text";
		CompoundBinaryTag side = nbt.getCompound(sideKey);
		ListBinaryTag existing = side.getList("messages", BinaryTagTypes.STRING);

		List<BinaryTag> updated = new ArrayList<>(4);
		for (int i = 0; i < 4; i++) {
			String current = i < existing.size() ? existing.getString(i) : "";
			updated.add(StringBinaryTag.stringBinaryTag(i == lineNum - 1 ? text : current));
		}

		CompoundBinaryTag newSide = side.put("messages", ListBinaryTag.listBinaryTag(BinaryTagTypes.STRING, updated));
		CompoundBinaryTag newNbt = nbt.put(sideKey, newSide);
		inst.setBlock(pos, block.withNbt(newNbt));
	}

	private @Nullable Instance resolveInstance(Event event) {
		if (instance != null) return instance.getSingle(event);
		var all = MinecraftServer.getInstanceManager().getInstances();
		return all.isEmpty() ? null : all.iterator().next();
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<? extends String> getReturnType() {
		return String.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "line " + line.toString(event, debug) + " of sign at " + point.toString(event, debug);
	}

}

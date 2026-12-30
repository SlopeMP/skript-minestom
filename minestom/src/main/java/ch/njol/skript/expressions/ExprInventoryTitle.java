package ch.njol.skript.expressions;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import ch.njol.skript.util.ComponentWrapper;
import ch.njol.util.coll.CollectionUtils;
import net.kyori.adventure.text.Component;
import net.minestom.server.inventory.AbstractInventory;
import net.minestom.server.inventory.Inventory;
import org.bukkit.event.Event;
import org.jspecify.annotations.Nullable;

import static ch.njol.skript.util.ComponentWrapper.toWrapper;

@Name("Inventory Title")
@Description("The title/name of an inventory. Can be set for custom inventories.")
@Examples("set inventory title of {_inv} to \"Shop\"")
public class ExprInventoryTitle extends SimplePropertyExpression<AbstractInventory, ComponentWrapper> {

	static {
		register(ExprInventoryTitle.class, ComponentWrapper.class, "inventory (name|title)", "inventories");
	}

	@Override
	public @Nullable ComponentWrapper convert(AbstractInventory from) {
		if (from instanceof Inventory inv) return toWrapper(inv.getTitle());
		return toWrapper(Component.text("Inventory"));
	}

	@Override
	public Class<?> @org.eclipse.jdt.annotation.Nullable [] acceptChange(Changer.ChangeMode mode) {
		return mode == Changer.ChangeMode.SET ? CollectionUtils.array(ComponentWrapper.class) : null;
	}

	@Override
	public void change(Event event, @org.eclipse.jdt.annotation.Nullable Object[] delta, Changer.ChangeMode mode) {
		if (delta == null || delta.length == 0 || !(delta[0] instanceof ComponentWrapper w)) return;
		for (AbstractInventory inv : getExpr().getArray(event)) {
			if (inv instanceof Inventory custom) {
				custom.setTitle(w.getComponent());
			}
		}
	}

	@Override
	protected String getPropertyName() {
		return "inventory title";
	}

	@Override
	public Class<? extends ComponentWrapper> getReturnType() {
		return ComponentWrapper.class;
	}

}

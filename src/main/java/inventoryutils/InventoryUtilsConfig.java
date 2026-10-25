package inventoryutils;

import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.annotations.MasterToggle;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;

public final class InventoryUtilsConfig extends Config {

	@MasterToggle
	public static boolean enabled = true;

	@Switch(
		title = "Shift + Left Click Drag", subcategory = "GUI Item Shifting",
		description = "Move full stacks of items by dragging over inventory slots."
	)
	public static boolean dragFullStacks = true;

	@Switch(
		title = "Shift + Right Click Drag", subcategory = "GUI Item Shifting",
		description = "Move all items except one from stacks by dragging over inventory slots."
	)
	public static boolean dragAllButOne = true;

	@Switch(
		title = "Ctrl + Left Click Drag", subcategory = "GUI Item Shifting",
		description = "Move single items from multiple stacks by dragging over inventory slots."
	)
	public static boolean dragSingleItems = true;

	@Switch(
		title = "Ctrl + Q", subcategory = "GUI Item Drops",
		description = "Drop the entire stack you're hovering over."
	)
	public static boolean guiDropStack = true;

	@Switch(
		title = "Ctrl + Shift + Q", subcategory = "GUI Item Drops",
		description = "Drop all items of the same type as the stack you're hovering over."
	)
	public static boolean guiDropAllMatching = true;

	@Switch(
		title = "Ctrl + Q", subcategory = "Hotbar Item Drops",
		description = "Drop the entire selected hotbar stack."
	)
	public static boolean hotbarDropStack = true;

	@Switch(
		title = "Ctrl + Shift + Q", subcategory = "Hotbar Item Drops",
		description = "Drop all items of the same type as the selected hotbar stack."
	)
	public static boolean hotbarDropAllMatching = true;

	public InventoryUtilsConfig() {
		super("inventoryutils.json", "Inventory Utils", Category.QOL);
	}
}

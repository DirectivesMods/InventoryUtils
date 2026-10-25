package inventoryutils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.client.ClientPlayerInteractionManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.screen.game.inventory.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;

public final class InventoryActions {

	private static final int PICKUP = 0;
	private static final int QUICK_MOVE = 1;
	private static final int THROW = 4;

	private static final int LEFT = 0;
	private static final int RIGHT = 1;

	private static final int OUTSIDE = -999;

	private final InventoryMenuScreen screen;
	private final InventoryMenu menu;

	public InventoryActions(InventoryMenuScreen screen) {
		this(screen, screen.menu);
	}

	public InventoryActions(InventoryMenu menu) {
		this(null, menu);
	}

	private InventoryActions(InventoryMenuScreen screen, InventoryMenu menu) {
		this.screen = screen;
		this.menu = menu;
	}

	public boolean handles(InventorySlot slot) {
		return !(screen instanceof CreativeInventoryScreen) || slot.inventory instanceof PlayerInventory;
	}

	public void moveStack(InventorySlot slot) {
		if (canTake(slot)) {
			click(slot, LEFT, QUICK_MOVE);
		}
	}

	public void moveAllButOne(InventorySlot slot) {
		ItemStack stack = slot.getItem();
		if (!canTake(slot) || stack.size <= 1 || !slot.isItemAllowed(stack)) {
			return;
		}
		if (isCreativeItemTab()) {
			deleteAllButOne(slot);
			return;
		}

		ItemStack rest = stack.copy();
		rest.size--;
		List<InventorySlot> targets = quickMoveTargets(slot, rest);
		if (targets.isEmpty()) {
			return;
		}

		click(slot, LEFT, PICKUP);
		click(slot, RIGHT, PICKUP);
		for (InventorySlot target : targets) {
			click(target, LEFT, PICKUP);
		}
		if (cursorItem() != null) {
			click(slot, LEFT, PICKUP);
		}
	}

	public void moveOne(InventorySlot slot) {
		ItemStack stack = slot.getItem();
		if (!canTake(slot) || !slot.isItemAllowed(stack)) {
			return;
		}
		if (isCreativeItemTab()) {
			deleteOne(slot);
			return;
		}

		ItemStack one = stack.copy();
		one.size = 1;
		List<InventorySlot> targets = quickMoveTargets(slot, one);
		if (targets.isEmpty()) {
			return;
		}

		click(slot, LEFT, PICKUP);
		click(targets.get(0), RIGHT, PICKUP);
		if (cursorItem() != null) {
			click(slot, LEFT, PICKUP);
		}
	}

	public void dropStack(InventorySlot slot) {
		if (canTake(slot)) {
			click(slot, RIGHT, THROW);
		}
	}

	public void dropAllMatching(InventorySlot slot) {
		if (!canTake(slot)) {
			return;
		}

		ItemStack reference = slot.getItem().copy();
		for (InventorySlot other : menu.slots) {
			if (other.inventory == slot.inventory && (other == slot || !isArmor(other))
				&& countMatching(other, reference) > 0 && canTake(other)) {
				dropWithCursor(other);
			}
		}
	}

	public static ItemStack cursorItem() {
		return Minecraft.getInstance().player.inventory.getCursorItem();
	}

	private void dropWithCursor(InventorySlot slot) {
		ClientPlayerInteractionManager interactionManager = Minecraft.getInstance().interactionManager;
		if (screen == null && interactionManager.hasCreativeInventory()) {
			ItemStack stack = slot.getItem();
			slot.setItem(null);
			interactionManager.addItemToCreativeMenu(null, slot.index);
			interactionManager.dropItemFromCreativeMenu(stack);
			return;
		}

		click(slot, LEFT, PICKUP);
		if (cursorItem() != null) {
			click(null, OUTSIDE, LEFT, PICKUP);
		}
	}

	private List<InventorySlot> quickMoveTargets(InventorySlot slot, ItemStack moving) {
		LocalClientPlayerEntity player = Minecraft.getInstance().player;
		InventoryMenu clickedMenu = screen instanceof CreativeInventoryScreen ? player.playerMenu : menu;
		List<InventorySlot> slots = menu.slots;
		ItemStack[] saved = new ItemStack[slots.size()];
		for (int i = 0; i < saved.length; i++) {
			saved[i] = ItemStack.copyOf(slots.get(i).getItem());
		}

		slot.setItem(moving.copy());
		clickedMenu.onClickSlot(slots.indexOf(slot), LEFT, QUICK_MOVE, player);

		List<InventorySlot> full = new ArrayList<>();
		List<InventorySlot> partial = new ArrayList<>();
		for (int i = 0; i < saved.length; i++) {
			InventorySlot other = slots.get(i);
			ItemStack item = other.getItem();
			if (other != slot && item != null && (saved[i] == null || item.size > saved[i].size)) {
				(item.size >= item.getMaxSize() ? full : partial).add(other);
			}
			if (!ItemStack.matches(item, saved[i])) {
				other.setItem(saved[i]);
			}
		}
		full.addAll(partial);
		return full;
	}

	private void deleteOne(InventorySlot slot) {
		if (slot.getItem().size > 1) {
			click(slot, LEFT, PICKUP);
			click(slot, RIGHT, PICKUP);
		}
		click(slot, LEFT, QUICK_MOVE);
		if (cursorItem() != null) {
			click(slot, LEFT, PICKUP);
		}
	}

	private void deleteAllButOne(InventorySlot slot) {
		click(slot, LEFT, PICKUP);
		click(slot, RIGHT, PICKUP);

		ItemStack rest = cursorItem();
		for (InventorySlot cell : menu.slots) {
			if (!handles(cell) && !ItemStack.matchesItem(cell.getItem(), rest)) {
				click(cell, LEFT, PICKUP);
				return;
			}
		}
		click(slot, LEFT, PICKUP);
	}

	private boolean isCreativeItemTab() {
		return screen instanceof CreativeInventoryScreen && CreativeInventoryScreen.selectedTab != CreativeModeTab.INVENTORY.getId();
	}

	private boolean canTake(InventorySlot slot) {
		return handles(slot) && slot.hasItem() && slot.canPickUp(Minecraft.getInstance().player);
	}

	private static boolean isArmor(InventorySlot slot) {
		return slot.inventory instanceof PlayerInventory inventory && IntStream.range(inventory.items.length, inventory.getSize()).anyMatch(id -> slot.equals(inventory, id));
	}

	private static int countMatching(InventorySlot slot, ItemStack reference) {
		ItemStack item = slot.getItem();
		return ItemStack.matchesItem(item, reference) && ItemStack.matchesNbt(item, reference) ? item.size : 0;
	}

	private void click(InventorySlot slot, int button, int action) {
		click(slot, slot.index, button, action);
	}

	private void click(InventorySlot slot, int index, int button, int action) {
		if (screen != null) {
			screen.clickSlot(slot, index, button, action);
		} else {
			Minecraft minecraft = Minecraft.getInstance();
			minecraft.interactionManager.clickSlot(menu.networkId, index, button, action, minecraft.player);
		}
	}
}

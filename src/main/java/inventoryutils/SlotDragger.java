package inventoryutils;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import net.minecraft.inventory.slot.InventorySlot;

public final class SlotDragger {

	private enum Mode {
		FULL_STACKS(0, false),
		ALL_BUT_ONE(1, false),
		SINGLE_ITEMS(0, true);

		private final int button;
		private final boolean control;

		Mode(int button, boolean control) {
			this.button = button;
			this.control = control;
		}

		private boolean isHeld(int button) {
			return Keys.undoMacControlClick(button) == this.button && Keys.isControlDown() == control && Screen.isShiftDown() != control;
		}

		private boolean isEnabled() {
			return switch (this) {
				case FULL_STACKS -> InventoryUtilsConfig.dragFullStacks;
				case ALL_BUT_ONE -> InventoryUtilsConfig.dragAllButOne;
				case SINGLE_ITEMS -> InventoryUtilsConfig.dragSingleItems;
			};
		}

		private void apply(InventoryActions actions, InventorySlot slot) {
			switch (this) {
				case FULL_STACKS -> actions.moveStack(slot);
				case ALL_BUT_ONE -> actions.moveAllButOne(slot);
				case SINGLE_ITEMS -> actions.moveOne(slot);
			}
		}
	}

	private final InventoryMenuScreen screen;
	private final Set<InventorySlot> visited = new HashSet<>();
	private InventoryActions actions;
	private Mode mode;
	private long pressTime;
	private int lastX;
	private int lastY;

	public SlotDragger(InventoryMenuScreen screen) {
		this.screen = screen;
	}

	public boolean start(InventorySlot slot, int button, int mouseX, int mouseY) {
		stop();
		for (Mode candidate : Mode.values()) {
			if (candidate.isHeld(button) && candidate.isEnabled()) {
				actions = new InventoryActions(screen);
				if (!actions.handles(slot)) {
					return false;
				}
				mode = candidate;
				pressTime = screen.lastUpdateTime;
				lastX = mouseX;
				lastY = mouseY;
				visit(slot);
				return true;
			}
		}
		return false;
	}

	public void drag(int mouseX, int mouseY, int button) {
		if (mode == null) {
			return;
		}
		if (screen.lastUpdateTime != pressTime || !mode.isHeld(button) || InventoryActions.cursorItem() != null) {
			stop();
			return;
		}

		int dx = mouseX - lastX;
		int dy = mouseY - lastY;
		int steps = Math.max(Math.abs(dx), Math.abs(dy));
		for (int i = 1; i <= steps; i++) {
			visit(screen.getSlot(lastX + dx * i / steps, lastY + dy * i / steps));
		}
		lastX = mouseX;
		lastY = mouseY;
	}

	public void stop() {
		mode = null;
		visited.clear();
	}

	private void visit(InventorySlot slot) {
		if (slot != null && visited.add(slot)) {
			mode.apply(actions, slot);
		}
	}
}

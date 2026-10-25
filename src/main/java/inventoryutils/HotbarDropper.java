package inventoryutils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;

public final class HotbarDropper {

	private final Minecraft minecraft;
	private boolean inventoryOpen;

	public HotbarDropper(Minecraft minecraft) {
		this.minecraft = minecraft;
	}

	public boolean dropAllMatching() {
		if (inventoryOpen) {
			return true;
		}

		if (minecraft.interactionManager.hasRidingInventory() || minecraft.player.inventory.getSelectedItem() == null) {
			return false;
		}

		minecraft.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Status.OPEN_INVENTORY_ACHIEVEMENT));
		unlockMouseWithoutCursor();
		inventoryOpen = true;
		return true;
	}

	public void tick() {
		if (!inventoryOpen) {
			return;
		}
		inventoryOpen = false;
		if (minecraft.screen != null) {
			return;
		}

		LocalClientPlayerEntity player = minecraft.player;
		PlayerInventory inventory = player.inventory;
		InventoryMenu menu = player.playerMenu;
		new InventoryActions(menu).dropAllMatching(menu.getSlot(inventory, inventory.selectedSlot));
		player.closeMenu();
	}

	private void unlockMouseWithoutCursor() {
		KeyBinding.releaseAll();
		minecraft.focused = false;
	}
}

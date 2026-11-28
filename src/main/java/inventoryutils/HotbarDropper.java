package inventoryutils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class HotbarDropper {

	private static boolean inventoryOpen;

	private HotbarDropper() {
	}

	public static boolean dropAllMatching() {
		if (inventoryOpen) {
			return true;
		}

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.interactionManager.hasRidingInventory() || minecraft.player.inventory.getSelectedItem() == null) {
			return false;
		}

		minecraft.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Status.OPEN_INVENTORY_ACHIEVEMENT));
		unlockMouseWithoutCursor(minecraft);
		inventoryOpen = true;
		return true;
	}

	public static void tick() {
		if (!inventoryOpen) {
			return;
		}
		inventoryOpen = false;

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.screen != null) {
			return;
		}

		LocalClientPlayerEntity player = minecraft.player;
		PlayerInventory inventory = player.inventory;
		InventoryMenu menu = player.playerMenu;
		minecraft.interactionManager.updateSelectedHotbarSlot();
		new InventoryActions(menu).dropAllMatching(menu.getSlot(inventory, inventory.selectedSlot));
		player.closeMenu();
		consumeScreenInput(minecraft);
	}

	public static void onServerClose() {
		inventoryOpen = false;
	}

	private static void unlockMouseWithoutCursor(Minecraft minecraft) {
		KeyBinding.releaseAll();
		minecraft.focused = false;
	}

	private static void consumeScreenInput(Minecraft minecraft) {
		if (Mouse.isCreated()) {
			while (Mouse.next()) {
			}
		}

		if (Keyboard.isCreated()) {
			while (Keyboard.next()) {
				minecraft.handleGuiKeyBindings();
			}
		}
	}
}

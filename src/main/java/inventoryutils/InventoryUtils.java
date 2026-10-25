package inventoryutils;

import net.fabricmc.api.ClientModInitializer;

public final class InventoryUtils implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		new InventoryUtilsConfig().preload();
	}
}

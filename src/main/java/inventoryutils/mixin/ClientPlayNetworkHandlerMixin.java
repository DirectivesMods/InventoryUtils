package inventoryutils.mixin;

import inventoryutils.HotbarDropper;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.CloseInventoryMenuS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {

	@Inject(method = "handleCloseInventoryMenu", at = @At("TAIL"))
	private void inventoryutils$cancelHotbarDrop(CloseInventoryMenuS2CPacket packet, CallbackInfo ci) {
		HotbarDropper.onServerClose();
	}
}

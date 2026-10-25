package inventoryutils.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import inventoryutils.InventoryActions;
import inventoryutils.InventoryUtilsConfig;
import inventoryutils.Keys;
import inventoryutils.SlotDragger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import net.minecraft.inventory.slot.InventorySlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryMenuScreen.class)
public abstract class InventoryMenuScreenMixin {

	@Shadow
	private InventorySlot hoveredSlot;

	@Unique
	private final SlotDragger inventoryutils$dragger = new SlotDragger((InventoryMenuScreen) (Object) this);

	@WrapOperation(
		method = "mouseClicked",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screen/game/inventory/InventoryMenuScreen;clickSlot(Lnet/minecraft/inventory/slot/InventorySlot;III)V"
		)
	)
	private void inventoryutils$startDrag(
		InventoryMenuScreen screen, InventorySlot slot, int index, int button, int action, Operation<Void> original,
		@Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY
	) {
		if (slot == null || !InventoryUtilsConfig.enabled || !inventoryutils$dragger.start(slot, button, mouseX, mouseY)) {
			original.call(screen, slot, index, button, action);
		}
	}

	@Inject(method = "mouseDragged", at = @At("HEAD"))
	private void inventoryutils$drag(int mouseX, int mouseY, int button, long duration, CallbackInfo ci) {
		inventoryutils$dragger.drag(mouseX, mouseY, button);
	}

	@Inject(method = "mouseReleased", at = @At("HEAD"))
	private void inventoryutils$stopDrag(int mouseX, int mouseY, int button, CallbackInfo ci) {
		inventoryutils$dragger.stop();
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void inventoryutils$dropItems(char chr, int key, CallbackInfo ci) {
		if (!InventoryUtilsConfig.enabled || key != Minecraft.getInstance().options.dropKey.getKeyCode() || !Keys.isControlDown()
			|| hoveredSlot == null || !hoveredSlot.hasItem() || InventoryActions.cursorItem() != null) {
			return;
		}

		InventoryActions actions = new InventoryActions((InventoryMenuScreen) (Object) this);
		if (!actions.handles(hoveredSlot)) {
			return;
		}

		if (Screen.isShiftDown()) {
			if (!InventoryUtilsConfig.guiDropAllMatching) {
				return;
			}
			actions.dropAllMatching(hoveredSlot);
		} else {
			if (!InventoryUtilsConfig.guiDropStack) {
				return;
			}
			actions.dropStack(hoveredSlot);
		}
		ci.cancel();
	}
}

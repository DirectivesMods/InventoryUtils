package inventoryutils.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import inventoryutils.HotbarDropper;
import inventoryutils.InventoryUtilsConfig;
import inventoryutils.Keys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

	@Unique
	private final HotbarDropper inventoryutils$hotbarDropper = new HotbarDropper((Minecraft) (Object) this);

	@Inject(method = "tick", at = @At("HEAD"))
	private void inventoryutils$finishHotbarDrop(CallbackInfo ci) {
		inventoryutils$hotbarDropper.tick();
	}

	@WrapOperation(
		method = "tick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/entity/living/player/LocalClientPlayerEntity;dropItem(Z)Lnet/minecraft/entity/ItemEntity;"
		)
	)
	private ItemEntity inventoryutils$dropSelectedItems(LocalClientPlayerEntity player, boolean whole, Operation<ItemEntity> original) {
		if (InventoryUtilsConfig.enabled && Keys.isControlDown()) {
			if (Screen.isShiftDown() && InventoryUtilsConfig.hotbarDropAllMatching && inventoryutils$hotbarDropper.dropAllMatching()) {
				return null;
			}
			whole |= InventoryUtilsConfig.hotbarDropStack;
		}
		return original.call(player, whole);
	}
}

package inventoryutils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;

public final class Keys {

	private Keys() {
	}

	public static boolean isControlDown() {
		return Screen.isControlDown() || isPhysicalControlDown();
	}

	public static int undoMacControlClick(int button) {
		return button == 1 && Minecraft.IS_MAC && isPhysicalControlDown() ? 0 : button;
	}

	private static boolean isPhysicalControlDown() {
		return Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
	}
}

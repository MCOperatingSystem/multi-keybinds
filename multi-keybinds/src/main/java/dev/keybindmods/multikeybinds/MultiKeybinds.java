package dev.keybindmods.multikeybinds;

import dev.keybindmods.lib.Lang;
import dev.keybindmods.lib.mc.Mc;
import dev.keybindmods.lib.mc.SmokeTest;
import dev.keybindmods.multikeybinds.core.MultiBindManager;
import dev.keybindmods.multikeybinds.core.MultiBindsUi;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.Screen;

public final class MultiKeybinds implements ClientModInitializer {
	public static final String MOD_ID = "multikeybinds";

	@Override
	public void onInitializeClient() {
		Lang.register(MOD_ID);
		MultiBindManager.init(McPlatform.INSTANCE);
	}

	private static boolean started;

	/** Runs on the first client tick: the game has finished starting and every mod has registered its key mappings. */
	private static void onClientStarted() {
		MultiBindManager.rebuild();
		if (SmokeTest.ENABLED) {
			MultiBindsUi screen = new MultiBindsUi(Mc.INSTANCE, McPlatform.INSTANCE);
			SmokeTest.register(screen);
			SmokeTest.register(screen.actionPicker(new dev.keybindmods.multikeybinds.core.MultiBind("key.keyboard.g")));
			SmokeTest.check(MultiKeybinds::checkTrigger);
		}
	}

	private static int tickCounter;

	public static void tick() {
		if (!started) {
			started = true;
			onClientStarted();
		}

		MultiBindManager.tick();
		SmokeTest.tick(++tickCounter);
	}

	/** Smoke test: a multi keybind on G presses jump and attack when G goes down, and lets go when it comes up. */
	private static String checkTrigger() {
		dev.keybindmods.multikeybinds.core.MultiBind bind = new dev.keybindmods.multikeybinds.core.MultiBind("key.keyboard.g");
		bind.actions.add(new dev.keybindmods.multikeybinds.core.MultiBind.Step("key.jump", 0));
		bind.actions.add(new dev.keybindmods.multikeybinds.core.MultiBind.Step("key.attack", 0));
		MultiBindManager.binds().add(bind);
		MultiBindManager.rebuild();
		net.minecraft.client.KeyMapping jump = dev.keybindmods.lib.mc.McKeys.get("key.jump");
		net.minecraft.client.KeyMapping attack = dev.keybindmods.lib.mc.McKeys.get("key.attack");
		while (jump.consumeClick()) {
			// clear earlier presses
		}

		com.mojang.blaze3d.platform.InputConstants.Key g = Mc.key("key.keyboard.g");
		net.minecraft.client.KeyMapping.set(g, true);
		net.minecraft.client.KeyMapping.click(g);
		boolean down = jump.isDown() && attack.isDown();
		boolean clicked = jump.consumeClick();
		net.minecraft.client.KeyMapping.set(g, false);
		boolean released = !jump.isDown() && !attack.isDown();
		MultiBindManager.binds().remove(bind);
		MultiBindManager.rebuild();
		if (!down) {
			return "jump/attack not held while G is down";
		}

		if (!clicked) {
			return "jump not clicked when G was pressed";
		}

		return released ? null : "jump/attack still held after G was let go";
	}

	public static void openScreen(final Screen parent) {
		Mc.open(new MultiBindsUi(Mc.INSTANCE, McPlatform.INSTANCE), parent);
	}

	/** The mod's screen, for Mod Menu's settings button. */
	public static Screen createScreen(final Screen parent) {
		return Mc.screen(new MultiBindsUi(Mc.INSTANCE, McPlatform.INSTANCE), parent);
	}
}

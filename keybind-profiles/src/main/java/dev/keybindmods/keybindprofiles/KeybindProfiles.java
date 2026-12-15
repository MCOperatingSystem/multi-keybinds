package dev.keybindmods.keybindprofiles;

import dev.keybindmods.keybindprofiles.core.Profile;
import dev.keybindmods.keybindprofiles.core.ProfileManager;
import dev.keybindmods.keybindprofiles.core.ProfilesUi;
import dev.keybindmods.lib.Lang;
import dev.keybindmods.lib.mc.Mc;
import dev.keybindmods.lib.mc.McKeys;
import dev.keybindmods.lib.mc.SmokeTest;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;

public final class KeybindProfiles implements ClientModInitializer {
	public static final String MOD_ID = "keybindprofiles";
	private static final String CATEGORY = "key.category.keybindprofiles.main";

	static KeyMapping nextKey;
	static KeyMapping previousKey;
	static KeyMapping openKey;

	/** This mod's own hotkeys stay the same in every profile, so you can always switch back. */
	public static boolean isOwnKey(final KeyMapping mapping) {
		return mapping == nextKey || mapping == previousKey || mapping == openKey;
	}

	/** This mod's hotkeys, unbound by default; added to the options' key list by a mixin. */
	public static KeyMapping[] ownKeys() {
		if (nextKey == null) {
			nextKey = McKeys.newMapping("key.keybindprofiles.next", CATEGORY, MOD_ID);
			previousKey = McKeys.newMapping("key.keybindprofiles.previous", CATEGORY, MOD_ID);
			openKey = McKeys.newMapping("key.keybindprofiles.open", CATEGORY, MOD_ID);
		}

		return new KeyMapping[] {nextKey, previousKey, openKey};
	}

	@Override
	public void onInitializeClient() {
		Lang.register(MOD_ID);
		ownKeys();
	}

	private static boolean started;

	/** Runs on the first client tick: the game has finished starting and every mod has registered its key mappings. */
	private static void onClientStarted() {
		ProfileManager.init(McPlatform.INSTANCE);
		SmokeTest.register(new ProfilesUi(Mc.INSTANCE));
		SmokeTest.check(KeybindProfiles::checkProfiles);
	}

	/** Smoke test: switching profiles swaps key binds, and keys from other versions survive. */
	private static String checkProfiles() {
		KeyMapping jump = McKeys.get("key.jump");
		String original = jump.saveString();
		Profile start = ProfileManager.active();
		start.keys.put("key.from.another.version", "key.keyboard.f24");
		Profile test = ProfileManager.create("Smoke test");
		if (test == null) {
			return "could not create a profile";
		}

		jump.setKey(Mc.key("key.keyboard.h"));
		KeyMapping.resetMapping();
		ProfileManager.syncActive();
		ProfileManager.switchTo(start);
		String afterBack = jump.saveString();
		ProfileManager.switchTo(test);
		String afterTest = jump.saveString();
		ProfileManager.switchTo(start);
		ProfileManager.delete(test);
		boolean kept = "key.keyboard.f24".equals(ProfileManager.active().keys.get("key.from.another.version"));
		ProfileManager.active().keys.remove("key.from.another.version");
		ProfileManager.syncActive();
		if (!original.equals(afterBack)) {
			return "switching back gave jump " + afterBack + " instead of " + original;
		}

		if (!"key.keyboard.h".equals(afterTest)) {
			return "the test profile gave jump " + afterTest + " instead of key.keyboard.h";
		}

		return kept ? null : "a key mapping from another version was dropped";
	}

	private static int tickCounter;

	public static void openScreen(final Screen parent) {
		Mc.open(new ProfilesUi(Mc.INSTANCE), parent);
	}

	/** The mod's screen, for Mod Menu's settings button. */
	public static Screen createScreen(final Screen parent) {
		return Mc.screen(new ProfilesUi(Mc.INSTANCE), parent);
	}

	public static String buttonLabel() {
		return Mc.INSTANCE.translate("keybindprofiles.open", ProfileManager.active().name);
	}

	/** Called at the end of every client tick. */
	public static void tick() {
		if (!started) {
			started = true;
			onClientStarted();
		}

		SmokeTest.tick(++tickCounter);
		if (nextKey == null || !ProfileManager.isReady()) {
			return;
		}

		int direction = 0;
		while (nextKey.consumeClick()) {
			direction++;
		}

		while (previousKey.consumeClick()) {
			direction--;
		}

		boolean open = false;
		while (openKey.consumeClick()) {
			open = true;
		}

		if (direction != 0) {
			Profile profile = ProfileManager.cycle(Integer.signum(direction));
			if (profile != null) {
				Mc.showOverlay(Mc.INSTANCE.translate("keybindprofiles.switched", profile.name));
			}
		}

		if (open && Mc.screen() == null) {
			openScreen(null);
		}
	}
}

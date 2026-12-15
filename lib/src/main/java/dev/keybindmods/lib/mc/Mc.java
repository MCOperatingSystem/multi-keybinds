package dev.keybindmods.lib.mc;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.lib.Host;
import dev.keybindmods.lib.UiScreen;
import java.io.File;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

/** The Minecraft-version-specific bits both mods share. */
public final class Mc implements Host {
	public static final Mc INSTANCE = new Mc();

	private Mc() {
	}

	public static Minecraft client() {
		return Minecraft.getInstance();
	}

	public static File configDir() {
		return FabricLoader.getInstance().getConfigDir().toFile();
	}

	public static Screen screen() {
		//? if >=26.2 {
		return client().gui.screen();
		//?} else
		/*return client().screen;*/
	}

	public static void setScreen(final Screen screen) {
		//? if >=26.2 {
		client().gui.setScreen(screen);
		//?} else
		/*client().setScreen(screen);*/
	}

	/** Plain text as this version's text component. */
	public static Component text(final String text) {
		//? if >=1.19 {
		return Component.literal(text);
		//?} else
		/*return new net.minecraft.network.chat.TextComponent(text);*/
	}

	/** Shows a short message above the hotbar. */
	public static void showOverlay(final String text) {
		//? if >=26.2 {
		client().gui.hud.setOverlayMessage(text(text), false);
		//?} else
		/*client().gui.setOverlayMessage(text(text), false);*/
	}

	/** The GLFW window handle. */
	public static long windowHandle() {
		//? if >=1.21.9 {
		return client().getWindow().handle();
		//?} else if >=1.15 {
		/*return client().getWindow().getWindow();
		*///?} else
		/*return client().window.getWindow();*/
	}

	// ---------------------------------------------------------------- keys

	/** The key with this version-neutral name, or {@code null} if this version has none. */
	public static InputConstants.Key key(final String name) {
		try {
			InputConstants.Key key = InputConstants.getKey(name);
			// Some versions answer unknown names with the "unknown" key instead of failing.
			return key == InputConstants.UNKNOWN && !"key.keyboard.unknown".equals(name) ? null : key;
		} catch (RuntimeException e) {
			return null;
		}
	}

	// ---------------------------------------------------------------- Host

	@Override
	public String translate(final String key, final Object... args) {
		String text = I18n.get(key, args);
		return text.equals(key) && dev.keybindmods.lib.Lang.get(key) != null ? dev.keybindmods.lib.Lang.format(key, args) : text;
	}

	@Override
	public boolean hasTranslation(final String key) {
		return !I18n.get(key).equals(key) || dev.keybindmods.lib.Lang.get(key) != null;
	}

	@Override
	public String keyDisplayName(final String name) {
		InputConstants.Key key = key(name);
		if (key == null) {
			String shortName = name.substring(name.lastIndexOf('.') + 1);
			return shortName.isEmpty() ? name : shortName.toUpperCase(Locale.ROOT) + "?";
		}

		//? if >=1.16 {
		return key.getDisplayName().getString();
		//?} else
		/*return net.minecraft.client.KeyMapping.createNameSupplier(name).get();*/
	}

	@Override
	public void open(final UiScreen screen) {
		setScreen(new UiAdapter(screen, screen()));
	}

	/** A vanilla screen showing {@code screen} that goes back to {@code parent} when it closes (for Mod Menu's settings button). */
	public static Screen screen(final UiScreen screen, final Screen parent) {
		return new UiAdapter(screen, parent);
	}

	/** Shows {@code screen}, coming back to {@code parent} when it closes. */
	public static void open(final UiScreen screen, final Screen parent) {
		setScreen(new UiAdapter(screen, parent));
	}

	@Override
	public void close(final UiScreen screen) {
		Screen current = screen();
		if (current instanceof UiAdapter && ((UiAdapter)current).ui == screen) {
			setScreen(((UiAdapter)current).parent);
		}
	}
}

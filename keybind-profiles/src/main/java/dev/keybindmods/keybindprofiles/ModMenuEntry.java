package dev.keybindmods.keybindprofiles;

//? if >=1.17 {
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
//?} else {
/*import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;
import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
*///?}

/** The settings button in Mod Menu's mod list. Only loaded when Mod Menu is installed. */
public final class ModMenuEntry implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return KeybindProfiles::createScreen;
	}
	//? if <1.17 {
	/*// Mod Menu 1.x asks for the mod id, and before 1.10 calls getConfigScreenFactory instead

	@Override
	public String getModId() {
		return "keybindprofiles";
	}

	@Override
	public Function<Screen, ? extends Screen> getConfigScreenFactory() {
		return KeybindProfiles::createScreen;
	}
	*///?}
}

package dev.farmcull;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Taste zum Öffnen des GUIs (Standard: J, in den Steuerungs-Einstellungen änderbar).
 * Falls diese Klasse nicht kompiliert (KeyBinding-API ab 1.21.9 geändert): Datei löschen
 * und in FarmCullClient die Zeile "FarmCullKeys.register();" entfernen. /farmcull gui geht weiterhin.
 */
public final class FarmCullKeys {
    private static KeyBinding open;

    private FarmCullKeys() {}

    public static void register() {
        open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.farmcull.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J,
            KeyBinding.Category.create(Identifier.of("farmcull", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new FarmCullScreen());
            }
        });
    }
}

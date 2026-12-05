package com.cursedculling.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class ModKeys {
    private ModKeys() {}

    private static final String CATEGORY = "key.categories.cursedculling";

    public static final KeyMapping CHANNEL = key("channel", GLFW.GLFW_KEY_V);
    public static final KeyMapping REINFORCE = key("reinforce", GLFW.GLFW_KEY_G);
    public static final KeyMapping OUTPUT = key("output", GLFW.GLFW_KEY_R);
    public static final KeyMapping RCT = key("rct", GLFW.GLFW_KEY_H);
    public static final KeyMapping RCT_OUTPUT = key("rct_output", GLFW.GLFW_KEY_J);

    private static KeyMapping key(String name, int keyCode) {
        return new KeyMapping("key.cursedculling." + name, InputConstants.Type.KEYSYM, keyCode, CATEGORY);
    }
}

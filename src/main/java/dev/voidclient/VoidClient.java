package dev.voidclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class VoidClient implements ClientModInitializer {

    public static boolean autoCrystal = false;
    public static boolean anchorMacro = false;
    public static boolean autoTotem = false;
    public static boolean autoSword = false;
    public static boolean playerHistory = false;
    public static boolean blackHole = true;

    private static boolean menuPressed = false;

    @Override
    public void onInitializeClient() {

        System.out.println("[VOID] Client initialized.");

        CombatModules.initialize();
        HistoryHud.initialize();
        VoidConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            boolean pressed = key(
                client,
                GLFW.GLFW_KEY_RIGHT_SHIFT
            );

            if (pressed && !menuPressed) {

                if (client.currentScreen instanceof VoidMenu) {
                    client.setScreen(null);

                } else if (client.currentScreen == null) {
                    client.setScreen(new VoidMenu());
                }
            }

            menuPressed = pressed;

            if (client.player == null ||
                client.world == null ||
                client.interactionManager == null) {

                CombatModules.clearHistory();
                return;
            }

            if (client.currentScreen != null) {
                return;
            }

            CombatModules.tick(client);
        });
    }

    public static boolean key(
       
        MinecraftClient client,
        int key
    ) {
        return GLFW.glfwGetKey(
            client.getWindow().getHandle(),
            key
        ) == GLFW.GLFW_PRESS;
    }
}

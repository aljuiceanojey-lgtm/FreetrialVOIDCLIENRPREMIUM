package dev.voidclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class VoidConfig {

    private static final Gson GSON =
        new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final Path FILE =
        FabricLoader.getInstance()
            .getConfigDir()
            .resolve("voidclient.json");

    private static class Settings {

        boolean autoCrystal = false;
        boolean anchorMacro = false;
        boolean autoTotem = false;
        boolean autoSword = false;
        boolean playerHistory = false;
        boolean blackHole = true;
    }

    public static void load() {

        if (!Files.exists(FILE)) {
            save();
            return;
        }

        try (
            Reader reader =
                Files.newBufferedReader(FILE)
        ) {

            Settings settings =
                GSON.fromJson(
                    reader,
                    Settings.class
                );

            if (settings == null) {
                return;
            }

            VoidClient.autoCrystal =
                settings.autoCrystal;

            VoidClient.anchorMacro =
                settings.anchorMacro;

            VoidClient.autoTotem =
                settings.autoTotem;

            VoidClient.autoSword =
                settings.autoSword;

            VoidClient.playerHistory =
                settings.playerHistory;

            VoidClient.blackHole =
                settings.blackHole;

            System.out.println(
                "[VOID] Configuration loaded."
            );

        } catch (Exception exception) {

            System.err.println(
                "[VOID] Failed to load configuration."
            );

            exception.printStackTrace();
        }
    }

    public static void save() {

        Settings settings = new Settings();

        settings.autoCrystal =
            VoidClient.autoCrystal;

        settings.anchorMacro =
            VoidClient.anchorMacro;

        settings.autoTotem =
            VoidClient.autoTotem;

        settings.autoSword =
            VoidClient.autoSword;

        settings.playerHistory =
            VoidClient.playerHistory;

        settings.blackHole =
            VoidClient.blackHole;

        try {

            Files.createDirectories(
                FILE.getParent()
            );

            try (
                Writer writer =
                    Files.newBufferedWriter(FILE)
            ) {

                GSON.toJson(
                    settings,
                    writer
                );
            }

            System.out.println(
                "[VOID] Configuration saved."
            );

        } catch (IOException exception) {

            System.err.println(
                "[VOID] Failed to save configuration."
            );

            exception.printStackTrace();
        }
    }
}

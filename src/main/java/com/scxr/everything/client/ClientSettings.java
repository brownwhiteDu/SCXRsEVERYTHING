package com.scxr.everything.client;

import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Client-side settings that survive a restart, stored in config/scxrs_everything-client.properties. */
public final class ClientSettings {
    private static final String FILE_NAME = "scxrs_everything-client.properties";
    private static final String SOUNDS_KEY = "pipeSlopSounds";

    private static Boolean soundsEnabled;

    private ClientSettings() {
    }

    public static boolean pipeSlopSounds() {
        if (soundsEnabled == null) {
            soundsEnabled = read();
        }
        return soundsEnabled;
    }

    public static void setPipeSlopSounds(boolean enabled) {
        soundsEnabled = enabled;
        write(enabled);
    }

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve(FILE_NAME);
    }

    private static boolean read() {
        Properties properties = new Properties();
        Path file = file();
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                properties.load(in);
            } catch (IOException ignored) {
            }
        }
        return Boolean.parseBoolean(properties.getProperty(SOUNDS_KEY, "true"));
    }

    private static void write(boolean enabled) {
        Properties properties = new Properties();
        Path file = file();
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                properties.load(in);
            } catch (IOException ignored) {
            }
        }
        properties.setProperty(SOUNDS_KEY, Boolean.toString(enabled));
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) {
                properties.store(out, "SCXRs Everything client settings");
            }
        } catch (IOException ignored) {
        }
    }
}

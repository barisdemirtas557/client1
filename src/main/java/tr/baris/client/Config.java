package tr.baris.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class Config {
    public static boolean showKeys = true;
    public static boolean showFps = true;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("barisclient.properties");
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            Properties p = new Properties();
            try (Reader r = Files.newBufferedReader(f)) { p.load(r); }
            showKeys = Boolean.parseBoolean(p.getProperty("showKeys", "true"));
            showFps = Boolean.parseBoolean(p.getProperty("showFps", "true"));
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try {
            Properties p = new Properties();
            p.setProperty("showKeys", String.valueOf(showKeys));
            p.setProperty("showFps", String.valueOf(showFps));
            try (Writer w = Files.newBufferedWriter(file())) { p.store(w, "Baris Client"); }
        } catch (Exception ignored) {
        }
    }
}

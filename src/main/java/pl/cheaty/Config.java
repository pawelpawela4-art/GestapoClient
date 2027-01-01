package pl.cheaty;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean hitbox = false;
    public boolean tracers = false;
    public boolean playersOnly = true;
    public boolean nameTags = false;
    public boolean autoDripstone = false;
    public boolean noPush = false;
    public boolean fastPlace = false;
    public boolean esp = false;
    public boolean antyWlotka = false;
    public boolean airStuck = false;
    public float antyWlotkaRange = 100f;
    public boolean transparent = false;
    public int color = 0;
    public java.util.Map<String, Integer> binds = new java.util.HashMap<>();
    public float expand = 0.3f;
    public boolean hitboxOverlay = false;
    public boolean arrayList = false;
    public boolean chatFilter = false;
    public String chatFilterText = "";
    public boolean blockEsp = false;
    public boolean cobwebPlacer = false;
    public boolean crystalOptimizer = false;
    public boolean antyKostka = false;
    public int hitboxColor = 0;
    public float range = 128f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("cheaty.json");
    }

    public static float clamp(float v, float min, float max) {
        return Float.isFinite(v) ? Math.max(min, Math.min(max, v)) : min;
    }

    public static Config load() {
        try {
            if (Files.exists(path())) {
                Config c = GSON.fromJson(Files.readString(path()), Config.class);
                if (c != null) {
                    c.expand = clamp(c.expand, 0f, 3f);
                    c.hitboxColor = Math.floorMod(c.hitboxColor, 5);
                    c.range = clamp(c.range, 16f, 256f);
                    c.color = Math.floorMod(c.color, 5);
                    c.antyWlotkaRange = clamp(c.antyWlotkaRange, 16f, 256f);
                    if (c.binds == null) c.binds = new java.util.HashMap<>();
                    return c;
                }
            }
        } catch (Exception e) {
            Cheaty.LOG.warn("Bad config, using defaults", e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(path(), GSON.toJson(this));
        } catch (Exception e) {
            Cheaty.LOG.warn("Cannot save config", e);
        }
    }
}

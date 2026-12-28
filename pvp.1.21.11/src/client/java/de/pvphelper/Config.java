package de.pvphelper;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Config {
    public static Config INSTANCE = new Config();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvphelper.json");

    public boolean lockEnabled = true;
    public Set<String> locked = new HashSet<>();
    public boolean hideTotem, hideRocket, hideMace;
    public Map<String, Float> scales = new HashMap<>();
    public boolean elytra = true;
    public int elytraX = 0, elytraY = 16;
    // 0 = C, 1 = zwischen C und B, 2 = B, 3 und 4 = größer
    public int elytraStep = 2;
    // Texturpfad -> Packname
    public Map<String, String> textures = new HashMap<>();
    public boolean totemCounter = true, totemPop = true;
    public float popSize = 1f, shieldSize = 1f;
    public boolean itemCounter = true, effectTimer = true;
    public Set<String> counted = new HashSet<>();
    public int counterX = 5, counterY = 40, timerRight = 1, timerTop = 1;
    public float counterSize = 1f, timerSize = 1f;
    public boolean hideOwnEffects, hideOtherEffects;

    public static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static boolean isLocked(ItemStack stack) {
        return INSTANCE.lockEnabled && !stack.isEmpty() && INSTANCE.locked.contains(id(stack));
    }

    public static float scale(ItemStack stack) {
        return INSTANCE.scales.getOrDefault(id(stack), 1f);
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) INSTANCE = new Gson().fromJson(Files.readString(FILE), Config.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(INSTANCE));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

package de.pvphelper;

import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/** Liest alle Packs und baut aus der Auswahl ein eigenes Pack, das ganz oben liegt. */
public class PackMixer {
    private static final String NAME = "pvphelper_mix";
    private static final String ROOT = "assets/minecraft/textures";

    public static List<String> packs(Path dir) {
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(p -> !p.getFileName().toString().equals(NAME))
                    .filter(p -> p.toString().endsWith(".zip") || Files.exists(p.resolve("pack.mcmeta")))
                    .map(p -> p.getFileName().toString()).sorted().toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    private interface PackAction {
        void run(Path root) throws IOException;
    }

    private static void open(Path source, PackAction action) throws IOException {
        if (Files.isDirectory(source)) {
            action.run(source);
        } else {
            try (FileSystem zip = FileSystems.newFileSystem(source)) {
                action.run(zip.getPath("/"));
            }
        }
    }

    /** Texturpfad (z. B. item/diamond_sword.png) -> Packs, die ihn ändern. */
    public static Map<String, List<String>> index(Path dir) {
        Map<String, List<String>> result = new TreeMap<>();
        for (String pack : packs(dir)) {
            try {
                open(dir.resolve(pack), root -> {
                    Path textures = root.resolve(ROOT);
                    if (!Files.isDirectory(textures)) return;
                    try (Stream<Path> files = Files.walk(textures)) {
                        files.map(p -> textures.relativize(p).toString().replace('\\', '/'))
                                .filter(p -> p.endsWith(".png"))
                                .forEach(p -> result.computeIfAbsent(p, k -> new ArrayList<>()).add(pack));
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return result;
    }

    public static byte[] read(Path dir, String pack, String texture) {
        byte[][] data = new byte[1][];
        try {
            open(dir.resolve(pack), root -> {
                Path file = root.resolve(ROOT).resolve(texture);
                if (Files.exists(file)) data[0] = Files.readAllBytes(file);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
        return data[0];
    }

    public static String apply(Minecraft mc) {
        try {
            Path dir = mc.getResourcePackDirectory();
            Path out = dir.resolve(NAME);
            delete(out);
            int[] count = {0};
            for (String pack : packs(dir)) {
                List<String> wanted = Config.INSTANCE.textures.entrySet().stream()
                        .filter(e -> e.getValue().equals(pack)).map(Map.Entry::getKey).toList();
                if (wanted.isEmpty()) continue;
                open(dir.resolve(pack), root -> {
                    for (String texture : wanted) {
                        // .mcmeta gehört zu animierten Texturen
                        for (String name : new String[]{texture, texture + ".mcmeta"}) {
                            Path file = root.resolve(ROOT).resolve(name);
                            if (!Files.exists(file)) continue;
                            Path target = out.resolve(ROOT).resolve(name);
                            Files.createDirectories(target.getParent());
                            Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
                            if (name.equals(texture)) count[0]++;
                        }
                    }
                    Path meta = root.resolve("pack.mcmeta");
                    if (count[0] > 0 && Files.exists(meta)) {
                        Files.copy(meta, out.resolve("pack.mcmeta"), StandardCopyOption.REPLACE_EXISTING);
                    }
                });
            }

            String id = "file/" + NAME;
            var repo = mc.getResourcePackRepository();
            repo.reload();
            List<String> selected = new ArrayList<>(repo.getSelectedIds());
            selected.remove(id);
            if (count[0] > 0) selected.add(id);
            repo.setSelected(selected);
            mc.options.resourcePacks.remove(id);
            mc.options.incompatibleResourcePacks.remove(id);
            if (count[0] > 0) {
                mc.options.resourcePacks.add(id);
                var mix = repo.getPack(id);
                if (mix != null && !mix.getCompatibility().isCompatible()) mc.options.incompatibleResourcePacks.add(id);
            }
            mc.options.save();
            mc.reloadResourcePacks();
            return count[0] + " Texturen übernommen";
        } catch (Exception e) {
            e.printStackTrace();
            return "Fehler, siehe latest.log";
        }
    }

    private static void delete(Path path) throws IOException {
        if (!Files.exists(path)) return;
        try (Stream<Path> files = Files.walk(path)) {
            for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
        }
    }
}

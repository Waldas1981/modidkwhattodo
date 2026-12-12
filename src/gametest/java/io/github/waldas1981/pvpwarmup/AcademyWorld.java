package io.github.waldas1981.pvpwarmup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;

/** Build a real 26.3 save. Export before the first lesson, then test a copy, never the download. */
final class AcademyWorld {
    private static final String NAME = "PvP Mastery Academy";
    private static final Set<String> WORLD_SETTINGS = Set.of(
        "data/minecraft/game_rules.dat", "data/minecraft/weather.dat",
        "data/minecraft/world_gen_settings.dat", "data/minecraft/world_clocks.dat");

    static TestWorldSave create(ClientGameTestContext context) {
        TestWorldSave save;
        try (var world = context.worldBuilder().create()) {
            save = world.getWorldSave();
            world.getServer().runOnServer(server -> new AcademyArena(server).build());
            context.waitTicks(3);
            if (context.computeOnClient(AcademyLink::current) != null) {
                throw new AssertionError("Coach activated in a normal world");
            }
        }
        try {
            Path raw = Files.move(save.getSaveDirectory(), Path.of("arena-source"));
            Path clean = Files.createDirectories(Path.of("export", NAME));
            writeLevelData(raw, clean);
            try (var paths = Files.walk(raw)) {
                for (Path path : paths.filter(Files::isRegularFile).toList()) {
                    Path relative = raw.relativize(path);
                    String name = relative.toString().replace('\\', '/');
                    // No player files, entity regions, session locks, per-player stats or backups.
                    if (WORLD_SETTINGS.contains(name)
                            || name.startsWith("dimensions/minecraft/overworld/region/") && name.endsWith(".mca")) {
                        copy(path, clean.resolve(relative));
                    }
                }
            }
            copyTree(Path.of(System.getProperty("pvpwarmup.pack")), clean.resolve("datapacks/pvpwarmup"));
            copy(Path.of(System.getProperty("pvpwarmup.icon")), clean.resolve("icon.png"));
            copyTree(clean, save.getSaveDirectory());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return save;
    }

    private static void writeLevelData(Path raw, Path clean) throws IOException {
        var root = NbtIo.readCompressed(raw.resolve("level.dat"), NbtAccounter.unlimitedHeap());
        var data = root.getCompound("Data").orElseThrow();
        if (data.getIntOr("DataVersion", -1) != 5023) {
            throw new AssertionError("Expected a Java Edition 26.3 world");
        }
        data.remove("singleplayer_uuid");
        data.remove("Player");
        data.remove("ServerBrands");
        data.putBoolean("WasModded", false);
        data.putString("LevelName", NAME);
        var packs = new CompoundTag();
        var enabled = new ListTag();
        enabled.add(StringTag.valueOf("vanilla"));
        enabled.add(StringTag.valueOf("file/pvpwarmup"));
        packs.put("Enabled", enabled);
        packs.put("Disabled", new ListTag());
        data.put("DataPacks", packs);
        NbtIo.writeCompressed(root, clean.resolve("level.dat"));
    }

    private static void copyTree(Path source, Path dest) throws IOException {
        try (var paths = Files.walk(source)) {
            for (Path file : paths.filter(Files::isRegularFile).toList()) {
                copy(file, dest.resolve(source.relativize(file)));
            }
        }
    }

    private static void copy(Path source, Path dest) throws IOException {
        Files.createDirectories(dest.getParent());
        Files.copy(source, dest);
    }
}

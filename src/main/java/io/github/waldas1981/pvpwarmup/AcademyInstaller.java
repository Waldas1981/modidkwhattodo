package io.github.waldas1981.pvpwarmup;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.zip.ZipInputStream;

/** Installs the JAR's bundled save only on request. Never merges with or updates an existing save. */
final class AcademyInstaller {
    static final String WORLD = "PvP Mastery Academy";
    static final String ARCHIVE = "pvpwarmup/academy.zip";

    static boolean ready(Path world) {
        return Files.isRegularFile(world.resolve("level.dat"))
            && Files.isRegularFile(world.resolve("datapacks/pvpwarmup/data/pvpwarmup/function/duel/start.mcfunction"));
    }

    static void install(Path archive, Path saves) throws IOException {
        saves = saves.toAbsolutePath().normalize();
        Path target = saves.resolve(WORLD);
        if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) throw new FileAlreadyExistsException(WORLD);
        Files.createDirectories(saves);
        Path staging = Files.createTempDirectory(saves, ".mastery-");
        try {
            try (var zip = new ZipInputStream(Files.newInputStream(archive))) {
                for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                    if (entry.isDirectory()) continue;
                    String name = entry.getName();
                    if (!name.startsWith(WORLD + "/") || name.contains("\\")) throw new IOException("Unexpected save path");
                    Path file = staging.resolve(name.substring(WORLD.length() + 1)).normalize();
                    if (!file.startsWith(staging)) throw new IOException("Unexpected save path");
                    Files.createDirectories(file.getParent());
                    Files.copy(zip, file);
                }
            }
            if (!ready(staging)) throw new IOException("Missing Academy world or duel pack");
            Files.move(staging, target);
        } catch (IOException | RuntimeException e) {
            // Clean only our temporary directory; a failed install can be retried.
            try (var paths = Files.walk(staging)) {
                for (var file : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
            throw e;
        }
    }
}

package io.github.waldas1981.pvpwarmup;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static io.github.waldas1981.pvpwarmup.AcademyInstaller.*;
import static org.junit.Assert.*;

public class AcademyInstallerTest {
    private static final String PACK = "datapacks/pvpwarmup/data/pvpwarmup/function/duel/start.mcfunction";
    @Rule public TemporaryFolder root = new TemporaryFolder();

    private Path archive(String... files) throws IOException {
        var path = root.newFile().toPath();
        try (var zip = new ZipOutputStream(Files.newOutputStream(path))) {
            for (String file : files) {
                zip.putNextEntry(new ZipEntry(WORLD + "/" + file));
                zip.write(42);
                zip.closeEntry();
            }
        }
        return path;
    }

    @Test public void oneCleanInstallationAndNeverOverwriteProgress() throws IOException {
        var saves = root.getRoot().toPath().resolve("saves");
        var world = saves.resolve(WORLD);
        var zip = archive("level.dat", PACK);
        assertFalse(ready(world));
        install(zip, saves);
        assertTrue(ready(world));
        Files.writeString(world.resolve("level.dat"), "my progress");
        assertThrows(FileAlreadyExistsException.class, () -> install(zip, saves));
        assertEquals("my progress", Files.readString(world.resolve("level.dat")));
    }

    @Test public void incompleteOrMisplacedContentsLeaveNoSaveOrTemporaryFolder() throws IOException {
        var saves = root.newFolder().toPath();
        assertThrows(IOException.class, () -> install(archive("level.dat"), saves));
        assertThrows(IOException.class, () -> install(archive("level.dat", PACK, "../outside"), saves));
        try (var files = Files.list(saves)) {
            assertEquals(0, files.count());
        }
    }
}

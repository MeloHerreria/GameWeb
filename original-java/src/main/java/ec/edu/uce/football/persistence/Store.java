
package ec.edu.uce.football.persistence;

import java.nio.file.*;
import java.util.*;
import java.io.*;

/**
 * Conserva configuración e historial en la carpeta del usuario.
 */
public class Store {

    public final Properties settings = new Properties();

    public final java.util.List<String> history = new ArrayList<>();

    public final Path folder;

    public Store(Path folder) {
        this.folder = folder;

        try {
            if (Files.exists(folder.resolve("settings.properties"))) {
                try (var in = Files.newInputStream(
                        folder.resolve("settings.properties")
                )) {
                    settings.load(in);
                }
            }

            if (Files.exists(folder.resolve("history.txt"))) {
                history.addAll(
                        Files.readAllLines(folder.resolve("history.txt"))
                );
            }

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void save() {
        try {
            Files.createDirectories(folder);

            try (var out = Files.newOutputStream(
                    folder.resolve("settings.properties")
            )) {
                settings.store(out, "Configuración");
            }

            Files.write(
                    folder.resolve("history.txt"),
                    history
            );

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

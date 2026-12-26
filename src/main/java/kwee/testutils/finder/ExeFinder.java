package kwee.testutils.finder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.stream.Stream;

public final class ExeFinder {

  private ExeFinder() {
    // Utility class
  }

  /**
   * Zoekt een .exe in de opgegeven directory, met standaard uitsluitingen
   * (setup.exe, uninstall.exe, etc.).
   *
   * @param directory de directory om in te zoeken
   * @return het pad naar de gevonden executable
   * @throws IOException           als de directory niet gelezen kan worden
   * @throws IllegalStateException als geen executable gevonden is
   */
  public static Path findExecutable(Path directory) throws IOException {
    return findExecutable(directory, null);
  }

  /**
   * Zoekt een .exe, optioneel gefilterd op naam-prefix.
   *
   * @param directory  de directory om in te zoeken
   * @param namePrefix optioneel prefix (bijv. "my-app-"), of null voor geen
   *                   filter
   */
  public static Path findExecutable(Path directory, String namePrefix)
      throws IOException {
    try (Stream<Path> files = Files.list(directory)) {
      return files.filter(Files::isRegularFile)
          .filter(p -> p.getFileName().toString().endsWith(".exe"))
          .filter(p -> !isExcluded(p.getFileName().toString()))
          .filter(p -> namePrefix == null
              || p.getFileName().toString().startsWith(namePrefix))
          .findFirst().orElseThrow(() -> new IllegalStateException(
              "Geen EXE-bestand gevonden in: " + directory));
    }
  }

  /**
   * Zoekt in de standaard "target" directory.
   */
  public static Path findExecutableInTarget() throws IOException {
    return findExecutable(Paths.get("target"));
  }

  /**
   * Retourneert een Optional in plaats van een exception te gooien.
   */
  public static Optional<Path> tryFindExecutable(Path directory)
      throws IOException {
    try (Stream<Path> files = Files.list(directory)) {
      return files.filter(Files::isRegularFile)
          .filter(p -> p.getFileName().toString().endsWith(".exe"))
          .filter(p -> !isExcluded(p.getFileName().toString())).findFirst();
    }
  }

  /**
   * Standaard uitgesloten bestandsnamen (case-insensitive). Breid deze lijst
   * uit naar behoefte.
   */
  private static boolean isExcluded(String fileName) {
    String lower = fileName.toLowerCase();
    return lower.endsWith("setup.exe") || lower.endsWith("uninstall.exe")
        || lower.endsWith("installer.exe");
  }
}

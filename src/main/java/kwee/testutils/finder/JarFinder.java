package kwee.testutils.finder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

import kwee.logger.MyLogger;

public final class JarFinder {
  private static final Logger LOGGER = MyLogger.getLogger();

  private JarFinder() {
    // Utility class
  }

  /**
   * Zoekt een executable JAR (met Main-Class in manifest) in de opgegeven
   * directory.
   *
   * @param directory de directory om in te zoeken
   * @return het pad naar de gevonden JAR
   * @throws IOException           als de directory niet gelezen kan worden
   * @throws IllegalStateException als geen executable JAR gevonden is
   */
  public static Path findExecutableJar(Path directory) throws IOException {
    return findExecutableJar(directory, null);
  }

  /**
   * Zoekt een executable JAR, optioneel gefilterd op naam-prefix.
   *
   * @param directory  de directory om in te zoeken
   * @param namePrefix optioneel prefix (bijv. "my-app-"), of null voor geen
   *                   filter
   */
  public static Path findExecutableJar(Path directory, String namePrefix)
      throws IOException {
    try (Stream<Path> files = Files.list(directory)) {
      return files.filter(Files::isRegularFile)
          .filter(p -> p.getFileName().toString().endsWith(".jar"))
          .filter(p -> !p.getFileName().toString().endsWith("-sources.jar"))
          .filter(p -> !p.getFileName().toString().endsWith("-javadoc.jar"))
          .filter(p -> !p.getFileName().toString().endsWith("-tests.jar"))
          .filter(p -> namePrefix == null
              || p.getFileName().toString().startsWith(namePrefix))
          .filter(JarFinder::hasMainClass).findFirst()
          .orElseThrow(() -> new IllegalStateException(
              "Geen executable JAR (met Main-Class) gevonden in: "
                  + directory));
    }
  }

  /**
   * Zoekt in de standaard "target" directory.
   */
  public static Path findExecutableJarInTarget() throws IOException {
    LOGGER.log(Level.INFO,
        "findExecutableJarInTarget / Target dir: " + Paths.get("target"));
    return findExecutableJar(Paths.get("target"));
  }

  /**
   * Retourneert een Optional in plaats van een exception te gooien.
   */
  public static Optional<Path> tryFindExecutableJar(Path directory)
      throws IOException {
    try (Stream<Path> files = Files.list(directory)) {
      return files.filter(Files::isRegularFile)
          .filter(p -> p.getFileName().toString().endsWith(".jar"))
          .filter(p -> !p.getFileName().toString().endsWith("-sources.jar"))
          .filter(p -> !p.getFileName().toString().endsWith("-javadoc.jar"))
          .filter(JarFinder::hasMainClass).findFirst();
    }
  }

  public static boolean hasMainClass(Path jar) {
    try (JarFile jf = new JarFile(jar.toFile())) {
      Manifest mf = jf.getManifest();
      return mf != null && mf.getMainAttributes()
          .getValue(Attributes.Name.MAIN_CLASS) != null;
    } catch (IOException e) {
      return false;
    }
  }
}
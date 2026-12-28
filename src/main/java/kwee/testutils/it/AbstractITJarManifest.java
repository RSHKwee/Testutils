package kwee.testutils.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import kwee.logger.MyLogger;
import kwee.testutils.finder.ExeFinder;
import kwee.testutils.finder.JarFinder;

/**
 * IT tests for checking if build resulted in executable images.
 */
public abstract class AbstractITJarManifest {
  private static final Logger LOGGER = MyLogger.getLogger();
  private Path jarPath;
  private Path exePath;

  protected abstract String mainClassName();

  protected abstract String mainClassPath();

  /**
   * Setup IT tests, search for jar
   */
  @BeforeEach
  public void setUp() {
    try {
      jarPath = JarFinder.findExecutableJarInTarget();
      assertTrue(jarPath.toFile().exists());
    } catch (IOException e) {
      LOGGER.log(Level.INFO, e.getMessage());
    }
  }

  /**
   * Check if jar has a manifest.
   * 
   * @throws Exception
   */
  @Test
  public void jarShouldHaveCorrectManifest() throws Exception {
    LOGGER.log(Level.INFO, "jarShouldHaveCorrectManifest");
    try (JarFile jar = new JarFile(jarPath.toFile().toString())) {
      Manifest manifest = jar.getManifest();
      assertNotNull(manifest);
      assertEquals(mainClassName(),
          manifest.getMainAttributes().getValue("Main-Class"));
      // Check if the main class is present in the JAR
      assertNotNull(jar.getEntry(mainClassPath()));
    }
  }
}

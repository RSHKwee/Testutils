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
public abstract class AbstractIT {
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

  /**
   * Check if the jar can be executed.
   * 
   * @throws Exception
   */
  @Test
  public void jarShouldStartSuccessfully() throws Exception {
    LOGGER.log(Level.INFO, "jarShouldStartSuccessfull");
    Process process = new ProcessBuilder("java", "-jar",
        jarPath.toFile().getAbsoluteFile().toString()).redirectErrorStream(true)
        .start();

    // Wacht op het proces, maximaal 5 seconden
    boolean exited = process.waitFor(5, TimeUnit.SECONDS);

    if (exited) {
      // Het proces is afgesloten, wat betekent dat het niet blijft draaien —
      // lees de uitvoer om de foutreden te vinden
      String output = new String(process.getInputStream().readAllBytes());
      fail("Het proces is voortijdig afgesloten, uitvoer:\n" + output);
    } else {
      // Het proces draait nog — opstarten geslaagd
      process.destroyForcibly();
    }
  }

  /**
   * Check if the excutable can be execurted.
   * 
   * @throws Exception
   */
  @Test
  public void exeShouldStartSuccessfully() throws Exception {
    LOGGER.log(Level.INFO, "exeShouldStartSuccessfully");
    try {
      exePath = ExeFinder.findExecutableInTarget();
      assertTrue(exePath.toFile().exists());
    } catch (IOException e) {
      LOGGER.log(Level.INFO, e.getMessage());
    }

    File exe = exePath.toFile();
    assertTrue(exe.exists());

    ProcessBuilder pb = new ProcessBuilder(exe.getAbsolutePath());
    pb.redirectErrorStream(true);
    pb.directory(exe.getParentFile());
    Process process = pb.start();

    boolean exited = process.waitFor(5, TimeUnit.SECONDS);
    if (exited) {
      String output = new String(process.getInputStream().readAllBytes());
      fail("osmmapper.exe is aborted, exitcode " + process.exitValue()
          + ", output:\n" + output);
    } else {
      // Collect all Child proecess and end them
      process.descendants().forEach(ProcessHandle::destroyForcibly);
      // End the main process
      process.destroyForcibly();
      // Wait till process has stopped/closed
      process.waitFor(3, TimeUnit.SECONDS);
    }
  }
}

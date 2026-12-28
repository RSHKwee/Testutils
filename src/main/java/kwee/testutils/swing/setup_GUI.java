package kwee.testutils.swing;

import javax.swing.JFrame;

import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.Robot;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.launcher.ApplicationLauncher;

public class setup_GUI {

  public static FrameFixture InitGUI(Class a_mainClass) {
    FrameFixture frame;
    // Launch your application or obtain a reference to an existing Swing frame
    // and
    // wait asecond.
    ApplicationLauncher.application(a_mainClass).start();
    // Robot en fixture ophalen; waitForIdle synchroniseert met de EDT
    // in plaats van een blinde sleep.
    Robot robot = BasicRobot.robotWithCurrentAwtHierarchy();
    robot.waitForIdle();

    // Haal het frame op dat door de applicatie is aangemaakt.
    JFrame l_frame = robot.finder().find(
        new org.assertj.swing.core.GenericTypeMatcher<JFrame>(JFrame.class) {
          @Override
          protected boolean isMatching(JFrame frame) {
            return frame.isShowing();
          }
        });

    frame = new FrameFixture(robot, l_frame);
    frame.robot().waitForIdle();
    return frame;
  }

}

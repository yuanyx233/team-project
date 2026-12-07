package use_case.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.exam.ExamController;
import interface_adapter.exam.ExamPresenter;
import interface_adapter.exam.ExamViewModel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import view.ExamView;

class ExamPresentationTest {
  @ParameterizedTest
  @CsvSource({
    "true,true,Used,Used",
    "true,false,Used,Not used",
    "false,false,Not used,Not used",
    ",,Not recorded,Not recorded"
  })
  void resultDisplaysRecordedSkillUsage(
      Boolean hint, Boolean shield, String hintText, String shieldText) {
    ExamViewModel model = new ExamViewModel();
    ExamOutputData.ResultSummary result =
        new ExamOutputData.ResultSummary(3, 3, true, 100, "A", hint, shield);
    new ExamPresenter(model).present(output(result));
    assertTrue(model.getState().result.contains("Hint: " + hintText));
    assertTrue(model.getState().result.contains("Shield: " + shieldText));
  }

  @Test
  void instructionsUseTheProvidedRules() {
    ExamViewModel model = new ExamViewModel();
    new ExamPresenter(model).present(output());
    String instructions = model.getState().instructions;
    assertTrue(instructions.contains("4 questions"));
    assertTrue(instructions.contains("30 Energy"));
    assertTrue(instructions.contains("80 HP"));
    assertTrue(instructions.contains("10 damage"));
  }

  @Test
  void healthBarsAndQuestionCounterUseTheProvidedLimits() throws Exception {
    AtomicReference<ExamView> view = new AtomicReference<>();
    SwingUtilities.invokeAndWait(
        () -> {
          ExamViewModel model = new ExamViewModel();
          view.set(new ExamView(new ExamController(input -> {}), model, () -> {}));
          new ExamPresenter(model).present(output());
        });
    SwingUtilities.invokeAndWait(
        () -> {
          List<Component> components = descendants(view.get());
          List<JProgressBar> bars = new ArrayList<>();
          for (Component component : components) {
            if (component instanceof JProgressBar) {
              bars.add((JProgressBar) component);
            }
          }
          assertEquals(2, bars.size());
          for (JProgressBar bar : bars) {
            assertEquals(80, bar.getMaximum());
            assertTrue(bar.getString().contains("/ 80 HP"));
          }
          assertTrue(
              components.stream()
                  .filter(JTextArea.class::isInstance)
                  .map(JTextArea.class::cast)
                  .anyMatch(text -> text.getText().contains("Question 2 / 4")));
        });
  }

  private ExamOutputData output() {
    return output(null);
  }

  private ExamOutputData output(ExamOutputData.ResultSummary result) {
    return new ExamOutputData(
        ExamOutputData.Stage.QUESTION,
        List.of(),
        70,
        "CS101",
        "Programming Foundation",
        2,
        "attempt",
        1,
        "Question",
        List.of("A", "B", "C", "D"),
        -1,
        70,
        60,
        true,
        true,
        false,
        false,
        4,
        80,
        10,
        30,
        "",
        result);
  }

  private List<Component> descendants(Container parent) {
    List<Component> result = new ArrayList<>();
    for (Component component : parent.getComponents()) {
      result.add(component);
      if (component instanceof Container) {
        result.addAll(descendants((Container) component));
      }
    }
    return result;
  }
}

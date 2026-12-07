package view;

import data_access.FileGameStateDataAccessObject;
import data_access.InMemoryMajorCatalog;
import entity.ChallengeResult;
import entity.GameDay;
import entity.Player;
import entity.Question;
import interface_adapter.exam.ExamController;
import interface_adapter.exam.ExamPresenter;
import interface_adapter.exam.ExamViewModel;
import interface_adapter.exam.ExamViewModel.Screen;
import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.swing.AbstractButton;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.exam.ExamInteractor;

import static org.junit.jupiter.api.Assertions.*;

class ExamViewTest {
    @TempDir Path directory;
    private ExamView view;
    private ExamViewModel model;

    @Test
    void longAnswersFitTheViewportAndRemainReachableInASmallerWindow() throws Exception {
        FileGameStateDataAccessObject state = new FileGameStateDataAccessObject(directory.resolve("layout.json"),
                new GameDay(1, LocalDate.of(2025, 9, 2)), new Player(100, 100));
        state.getAcademicRecord().confirmMajor(InMemoryMajorCatalog.predefined().findById("cs").orElseThrow());
        List<String> answers = List.of(
                "Documentation should never be changed after it is first written.",
                "Documentation is only needed during development; it is not needed after a program is completed.",
                "Documentation helps when programmers collaborate but not when a programmer works individually on a project.",
                "Documentation is useful during initial program development and also when modifications are made "
                        + "to existing programs.");
        List<Question> questions = IntStream.range(0, 5).mapToObj(i -> new Question("layout-" + i,
                "Which of the following is a true statement about program documentation?", answers, 3, null))
                .collect(Collectors.toList());
        SwingUtilities.invokeAndWait(() -> {
            model = new ExamViewModel();
            view = new ExamView(new ExamController(new ExamInteractor(state,
                    (topic, purpose, count) -> questions, new ExamPresenter(model))), model, () -> { });
            view.refresh();
        });
        waitFor(() -> ready("View Exam"));
        click("View Exam");
        waitFor(() -> ready("Start Boss Battle"));
        click("Start Boss Battle");
        waitFor(() -> ready("Submit Answer"));

        SwingUtilities.invokeAndWait(() -> {
            assertAnswersVisible(answers, 900, 650, false);
            assertAnswersVisible(answers, 720, 480, true);
        });
    }

    private void assertAnswersVisible(List<String> answers, int width, int height, boolean mayScroll) {
        view.setSize(width, height);
        layout(view);
        for (int index = 0; index < answers.size(); index++) {
            AbstractButton answer = button(view, (char) ('A' + index) + ". " + answers.get(index));
            assertNotNull(answer);
            assertTrue(answer.isEnabled());
            JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, answer);
            JViewport viewport = scroll.getViewport();
            if (mayScroll) {
                answer.scrollRectToVisible(new Rectangle(answer.getSize()));
            }
            Rectangle bounds = SwingUtilities.convertRectangle(answer.getParent(), answer.getBounds(), viewport);
            assertTrue(new Rectangle(viewport.getSize()).contains(bounds),
                    "Answer " + (index + 1) + " is clipped at width " + width + ": " + bounds);
        }
    }

    private void layout(Container container) {
        container.doLayout();
        for (Component component : container.getComponents()) {
            if (component instanceof Container) {
                layout((Container) component);
            }
        }
    }

    @Test
    void playBattleWithSkillsThroughSwingButtons() throws Exception {
        FileGameStateDataAccessObject state = new FileGameStateDataAccessObject(directory.resolve("save.json"),
                new GameDay(1, LocalDate.of(2025, 9, 2)), new Player(100, 100));
        state.getAcademicRecord().confirmMajor(InMemoryMajorCatalog.predefined().findById("cs").orElseThrow());
        state.startChallenge("CS101", "class", 20);
        state.completeChallenge("CS101", "class", new ChallengeResult(2, 3));
        List<Question> questions = IntStream.range(0, 5).mapToObj(i -> new Question("q" + i, "Question " + i,
                List.of("Correct", "Wrong", "Wrong two", "Wrong three"), 0, null)).collect(Collectors.toList());
        AtomicBoolean returned = new AtomicBoolean();
        SwingUtilities.invokeAndWait(() -> {
            model = new ExamViewModel();
            ExamPresenter presenter = new ExamPresenter(model);
            view = new ExamView(new ExamController(new ExamInteractor(state,
                    (topic, purpose, count) -> questions, presenter)), model, () -> returned.set(true));
            view.refresh();
        });
        waitFor(() -> ready("View Exam"));
        click("View Exam");
        waitFor(() -> ready("Start Boss Battle"));
        click("Start Boss Battle");
        waitFor(() -> ready("Hint"));
        click("Hint");
        waitFor(() -> model.getState().eliminatedOption == 1 && ready("Shield"));
        SwingUtilities.invokeAndWait(() -> assertFalse(button(view, "B. Wrong").isEnabled()));
        click("Shield");
        waitFor(() -> model.getState().shieldActive && ready("Submit Answer"));
        click("C. Wrong two");
        click("Submit Answer");
        waitFor(() -> ready("Next Question"));
        assertEquals(60, model.getState().playerHp);
        assertFalse(model.getState().shieldActive);
        click("Next Question");
        for (int i = 0; i < 3; i++) {
            waitFor(() -> ready("Submit Answer"));
            click("A. Correct");
            click("Submit Answer");
            String next = i == 2 ? "View Result" : "Next Question";
            waitFor(() -> ready(next));
            click(next);
        }
        waitFor(() -> model.getState().stage == Screen.RESULT && ready("Back to Street"));
        assertTrue(model.getState().result.contains("Grade: B"));
        assertTrue(model.getState().result.contains("Hint: Used"));
        assertTrue(model.getState().result.contains("Shield: Used"));
        assertEquals(40, state.getPlayer().getEnergy());
        assertNotNull(state.getAcademicRecord().getCourseProgress().get("CS101").getExamResult());
        String resultText = model.getState().result;
        click("Other Courses");
        waitFor(() -> ready("View Exam"));
        click("View Exam");
        waitFor(() -> model.getState().stage == Screen.RESULT && ready("Other Courses"));
        assertEquals(resultText, model.getState().result);
        click("Back to Street");
        waitFor(returned::get);
    }

    private void click(String text) throws Exception {
        SwingUtilities.invokeAndWait(() -> button(view, text).doClick());
    }

    private boolean ready(String text) {
        AbstractButton button = button(view, text);
        return button != null && button.isEnabled();
    }

    private AbstractButton button(Container parent, String text) {
        for (Component component : parent.getComponents()) {
            if (component instanceof AbstractButton) {
                AbstractButton button = (AbstractButton) component;
                if (text.equals(button.getAccessibleContext().getAccessibleName())) {
                    return button;
                }
            }
            if (component instanceof Container) {
                AbstractButton found = button((Container) component, text);
                if (found != null) { return found; }
            }
        }
        return null;
    }

    private void waitFor(BooleanSupplier condition) throws Exception {
        AtomicBoolean ready = new AtomicBoolean();
        long deadline = System.nanoTime() + 5_000_000_000L;
        while (!ready.get() && System.nanoTime() < deadline) {
            SwingUtilities.invokeAndWait(() -> ready.set(condition.getAsBoolean()));
            if (!ready.get()) { Thread.sleep(10); }
        }
        assertTrue(ready.get(), "Exam page did not finish updating");
    }
}

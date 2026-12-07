package interface_adapter.exam;

import java.util.List;
import java.util.stream.Collectors;
import use_case.exam.ExamOutputBoundary;
import use_case.exam.ExamOutputData;

/** Turns exam output into labels and screen state. */
public final class ExamPresenter implements ExamOutputBoundary {
  private final ExamViewModel model;

  /** Connects the presenter to the display model. */
  public ExamPresenter(ExamViewModel model) {
    this.model = model;
  }

  @Override
  public void present(ExamOutputData data) {
    List<ExamViewModel.CourseItem> courses =
        data.courses.stream()
            .map(
                course ->
                    new ExamViewModel.CourseItem(
                        course.id, course.name + (course.completed ? " (completed)" : "")))
            .collect(Collectors.toList());
    String instructions =
        String.format(
            "Up to %d questions. Entry costs %d Energy. Both fighters start at %d HP.\n"
                + "Correct: deal %d damage. Incorrect: take %d damage.\n"
                + "Preparation points: %d. Hint needs 1; Shield needs 2.\n"
                + "Each skill is usable once. Win or lose, this exam cannot be retaken.",
            data.questionCount,
            data.energyCost,
            data.maxHp,
            data.damage,
            data.damage,
            data.preparationPoints);
    String result =
        data.result == null
            ? ""
            : String.format(
                "%s\n%d / %d correct\nScore: %.1f%%\nGrade: %s\nHint: %s\nShield: %s",
                data.result.won ? "Final Monster defeated!" : "Exam battle lost.",
                data.result.correctCount,
                data.result.answeredCount,
                data.result.score,
                data.result.grade,
                skillUsage(data.result.hintUsed),
                skillUsage(data.result.shieldUsed));
    model.setState(
        new ExamViewModel.State(
            ExamViewModel.Screen.valueOf(data.stage.name()),
            courses,
            data.courseId,
            data.courseName,
            instructions,
            "Energy: " + data.energy,
            data.attemptId,
            data.questionIndex,
            data.question,
            data.options,
            data.eliminatedOption,
            data.playerHp,
            data.bossHp,
            data.maxHp,
            data.questionCount,
            data.hintAvailable,
            data.shieldAvailable,
            data.shieldActive,
            data.finished,
            data.feedback,
            result));
  }

  @Override
  public void presentError(String message) {
    model.setError(message);
  }

  private String skillUsage(Boolean used) {
    if (used == null) {
      return "Not recorded";
    }
    return used ? "Used" : "Not used";
  }
}

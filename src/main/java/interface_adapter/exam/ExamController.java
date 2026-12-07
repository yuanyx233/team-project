package interface_adapter.exam;

import use_case.exam.ExamInputBoundary;
import use_case.exam.ExamInputData;
import use_case.exam.ExamInputData.Action;

/** Passes exam screen actions to the input boundary. */
public final class ExamController {
  private final ExamInputBoundary input;

  /** Connects the controller to the exam use case. */
  public ExamController(ExamInputBoundary input) {
    this.input = input;
  }

  /** Opens the assigned course list. */
  public void open() {
    send(Action.OPEN, "", "", 0, -1, false);
  }

  /** Selects a course for confirmation or result viewing. */
  public void select(String courseId) {
    send(Action.SELECT, courseId, "", 0, -1, false);
  }

  /** Requests a battle for the selected course. */
  public void start(String courseId) {
    send(Action.START, courseId, "", 0, -1, false);
  }

  /** Submits an option for the current question. */
  public void answer(String attemptId, int questionIndex, int answerIndex) {
    send(Action.ANSWER, "", attemptId, questionIndex, answerIndex, false);
  }

  /** Moves past feedback to the next question or result. */
  public void next(String attemptId, int questionIndex) {
    send(Action.NEXT, "", attemptId, questionIndex, -1, false);
  }

  /** Requests the hint for the current question. */
  public void hint(String attemptId, int questionIndex) {
    send(Action.HINT, "", attemptId, questionIndex, -1, false);
  }

  /** Requests the shield during the current question. */
  public void shield(String attemptId, int questionIndex) {
    send(Action.SHIELD, "", attemptId, questionIndex, -1, false);
  }

  /** Leaves the screen, confirming abandonment when needed. */
  public void leave(boolean confirmed) {
    send(Action.LEAVE, "", "", 0, -1, confirmed);
  }

  private void send(
      Action action,
      String courseId,
      String attemptId,
      int questionIndex,
      int answerIndex,
      boolean confirmed) {
    input.execute(
        new ExamInputData(action, courseId, attemptId, questionIndex, answerIndex, confirmed));
  }
}

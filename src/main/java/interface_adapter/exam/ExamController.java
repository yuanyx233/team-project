package interface_adapter.exam;

import use_case.exam.ExamInputBoundary;
import use_case.exam.ExamInputData;
import use_case.exam.ExamInputData.Action;

public final class ExamController {
    private final ExamInputBoundary input;

    public ExamController(ExamInputBoundary input) {
        this.input = input;
    }

    public void open() {
        send(Action.OPEN, "", "", 0, -1, false);
    }

    public void select(String courseId) {
        send(Action.SELECT, courseId, "", 0, -1, false);
    }

    public void start(String courseId) {
        send(Action.START, courseId, "", 0, -1, false);
    }

    public void answer(String attemptId, int questionIndex, int answerIndex) {
        send(Action.ANSWER, "", attemptId, questionIndex, answerIndex, false);
    }

    public void next(String attemptId, int questionIndex) {
        send(Action.NEXT, "", attemptId, questionIndex, -1, false);
    }

    public void hint(String attemptId, int questionIndex) {
        send(Action.HINT, "", attemptId, questionIndex, -1, false);
    }

    public void shield(String attemptId, int questionIndex) {
        send(Action.SHIELD, "", attemptId, questionIndex, -1, false);
    }

    public void leave(boolean confirmed) {
        send(Action.LEAVE, "", "", 0, -1, confirmed);
    }

    private void send(Action action, String courseId, String attemptId, int questionIndex,
                      int answerIndex, boolean confirmed) {
        input.execute(new ExamInputData(action, courseId, attemptId, questionIndex, answerIndex, confirmed));
    }
}

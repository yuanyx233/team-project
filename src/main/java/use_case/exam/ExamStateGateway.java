package use_case.exam;

import entity.AcademicRecord;
import entity.ExamResult;
import entity.Player;
import use_case.question.QuestionTopic;

/** Provides shared course progress and activity operations for exams. */
public interface ExamStateGateway {
  /** Provides the player's assigned courses and completed work. */
  AcademicRecord getAcademicRecord();

  /** Provides the player whose energy is charged. */
  Player getPlayer();

  /** Finds the question topic for an assigned course. */
  QuestionTopic getQuestionTopic(String courseId);

  /** Checks shared state, charges energy and claims the activity. */
  void startExam(String courseId, String attemptId, int energyCost);

  /** Records the result and releases the activity. */
  void completeExam(String courseId, String attemptId, ExamResult result);

  /** Releases an unfinished attempt without refunding energy. */
  void abandonExam(String attemptId);
}

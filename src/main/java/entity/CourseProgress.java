package entity;

import java.util.Objects;
import java.util.Optional;

/**
 * Completed work for one assigned course. Exam progress is owned by UC3.
 */
public final class CourseProgress {
  private final String courseId;
  private ChallengeResult challengeResult;
  private int lastChallengeDay;
  private int preparationPoints;
  private ExamResult examResult;

  public CourseProgress(String courseId) {
    if (courseId == null || courseId.isBlank()) {
      throw new IllegalArgumentException("Course ID cannot be blank.");
    }
    this.courseId = courseId;
  }

  public String getCourseId() {
    return courseId;
  }

  public synchronized Optional<ChallengeResult> getChallengeResult() {
    return Optional.ofNullable(challengeResult);
  }

  public synchronized Optional<ChallengeResult> getChallengeResultOn(int dayNumber) {
    return dayNumber == lastChallengeDay ? getChallengeResult() : Optional.empty();
  }

  public synchronized int getPreparationPoints() {
    return preparationPoints;
  }

  public synchronized int getLastChallengeDay() {
    return lastChallengeDay;
  }

  /**
   * Records the first day's completed work.
   */
  public synchronized void recordChallengeResult(ChallengeResult result) {
    recordChallengeResult(1, result);
  }

  /** Records a new day's result and keeps the best score for exam preparation. */
  public synchronized void recordChallengeResult(int dayNumber, ChallengeResult result) {
    Objects.requireNonNull(result, "Challenge result cannot be null.");
    if (dayNumber < 1) {
      throw new IllegalArgumentException("Challenge day must be at least 1.");
    }
    if (dayNumber <= lastChallengeDay) {
      throw new IllegalStateException("This course's class challenge is already completed today.");
    }
    challengeResult = result;
    lastChallengeDay = dayNumber;
    preparationPoints = Math.max(preparationPoints, result.getPreparationPoints());
  }

  /** Restores the latest daily result and the best preparation score from a checkpoint. */
  public synchronized void restoreChallengeResult(
      int dayNumber, ChallengeResult result, int bestPoints) {
    Objects.requireNonNull(result, "Challenge result cannot be null.");
    if (bestPoints < result.getPreparationPoints() || bestPoints > result.getQuestionCount()) {
      throw new IllegalArgumentException("Invalid best preparation points.");
    }
    recordChallengeResult(dayNumber, result);
    preparationPoints = Math.max(preparationPoints, bestPoints);
  }

  public synchronized ExamResult getExamResult() {
    return examResult;
  }

  public synchronized void completeExam(ExamResult result) {
    Objects.requireNonNull(result);
    if (examResult != null) {
      throw new IllegalStateException("This exam is already completed.");
    }
    examResult = result;
  }
}

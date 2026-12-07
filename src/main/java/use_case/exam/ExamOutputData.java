package use_case.exam;

import java.util.List;

/** Immutable values sent to the exam presenter. */
public final class ExamOutputData {
  /** The current step in the exam workflow. */
  public enum Stage {
    COURSES,
    CONFIRM,
    QUESTION,
    FEEDBACK,
    RESULT,
    LEFT
  }

  /** Course values needed by the presenter. */
  public static final class CourseSummary {
    public final String id;
    public final String name;
    public final boolean completed;

    CourseSummary(String id, String name, boolean completed) {
      this.id = id;
      this.name = name;
      this.completed = completed;
    }
  }

  /** Completed result values needed by the presenter. */
  public static final class ResultSummary {
    public final int correctCount;
    public final int answeredCount;
    public final boolean won;
    public final double score;
    public final String grade;
    public final Boolean hintUsed;
    public final Boolean shieldUsed;

    ResultSummary(
        int correctCount,
        int answeredCount,
        boolean won,
        double score,
        String grade,
        Boolean hintUsed,
        Boolean shieldUsed) {
      this.correctCount = correctCount;
      this.answeredCount = answeredCount;
      this.won = won;
      this.score = score;
      this.grade = grade;
      this.hintUsed = hintUsed;
      this.shieldUsed = shieldUsed;
    }
  }

  public final Stage stage;
  public final List<CourseSummary> courses;
  public final int energy;
  public final String courseId;
  public final String courseName;
  public final int preparationPoints;
  public final String attemptId;
  public final int questionIndex;
  public final String question;
  public final List<String> options;
  public final int eliminatedOption;
  public final int playerHp;
  public final int bossHp;
  public final boolean hintAvailable;
  public final boolean shieldAvailable;
  public final boolean shieldActive;
  public final boolean finished;
  public final int questionCount;
  public final int maxHp;
  public final int damage;
  public final int energyCost;
  public final String feedback;
  public final ResultSummary result;

  ExamOutputData(
      Stage stage,
      List<CourseSummary> courses,
      int energy,
      String courseId,
      String courseName,
      int preparationPoints,
      String attemptId,
      int questionIndex,
      String question,
      List<String> options,
      int eliminatedOption,
      int playerHp,
      int bossHp,
      boolean hintAvailable,
      boolean shieldAvailable,
      boolean shieldActive,
      boolean finished,
      int questionCount,
      int maxHp,
      int damage,
      int energyCost,
      String feedback,
      ResultSummary result) {
    this.stage = stage;
    this.courses = List.copyOf(courses);
    this.energy = energy;
    this.courseId = courseId;
    this.courseName = courseName;
    this.preparationPoints = preparationPoints;
    this.attemptId = attemptId;
    this.questionIndex = questionIndex;
    this.question = question;
    this.options = List.copyOf(options);
    this.eliminatedOption = eliminatedOption;
    this.playerHp = playerHp;
    this.bossHp = bossHp;
    this.hintAvailable = hintAvailable;
    this.shieldAvailable = shieldAvailable;
    this.shieldActive = shieldActive;
    this.finished = finished;
    this.questionCount = questionCount;
    this.maxHp = maxHp;
    this.damage = damage;
    this.energyCost = energyCost;
    this.feedback = feedback;
    this.result = result;
  }
}

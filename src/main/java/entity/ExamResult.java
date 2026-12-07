package entity;

/** Keeps the score and outcome of a completed exam. */
public final class ExamResult {
  private final int correctCount;
  private final int answeredCount;
  private final boolean won;
  private final Boolean hintUsed;
  private final Boolean shieldUsed;

  /** Takes the result from a finished battle. */
  public ExamResult(ExamBattle battle) {
    if (!battle.isFinished()) {
      throw new IllegalStateException("Finish the battle before recording a result.");
    }
    correctCount = battle.getCorrectCount();
    answeredCount = battle.getAnsweredCount();
    won = battle.hasWon();
    hintUsed = battle.isHintUsed();
    shieldUsed = battle.isShieldUsed();
  }

  /** Restores a completed result from saved values. */
  public ExamResult(int correctCount, int answeredCount, boolean won) {
    this(correctCount, answeredCount, won, null, null);
  }

  /** Restores the result and skill usage, with null values for older checkpoints. */
  public ExamResult(
      int correctCount, int answeredCount, boolean won, Boolean hintUsed, Boolean shieldUsed) {
    if (answeredCount < 3
        || answeredCount > ExamBattle.MAX_QUESTIONS
        || correctCount < 0
        || correctCount > 3
        || correctCount > answeredCount
        || answeredCount - correctCount > 4
        || won != (correctCount == 3)
        || (hintUsed == null) != (shieldUsed == null)
        || (!won && answeredCount < ExamBattle.MAX_QUESTIONS && answeredCount - correctCount < 3)) {
      throw new IllegalArgumentException("Invalid exam result.");
    }
    this.correctCount = correctCount;
    this.answeredCount = answeredCount;
    this.won = won;
    this.hintUsed = hintUsed;
    this.shieldUsed = shieldUsed;
  }

  /** Whether Hint was used, or null when the saved result has no skill record. */
  public Boolean getHintUsed() {
    return hintUsed;
  }

  /** Whether Shield was used, or null when the saved result has no skill record. */
  public Boolean getShieldUsed() {
    return shieldUsed;
  }

  public int getCorrectCount() {
    return correctCount;
  }

  public int getAnsweredCount() {
    return answeredCount;
  }

  public double getScore() {
    return correctCount * 100.0 / answeredCount;
  }

  /** Converts the percentage score to a letter grade. */
  public String getGrade() {
    double score = getScore();
    if (score >= 80) {
      return "A";
    }
    if (score >= 70) {
      return "B";
    }
    if (score >= 60) {
      return "C";
    }
    if (score >= 50) {
      return "D";
    }
    return "F";
  }

  /** Checks whether the recorded battle was won. */
  public boolean hasWon() {
    return won;
  }
}

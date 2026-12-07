package entity;

/** Tracks health, answers and the two exam skills. */
public class ExamBattle {
  public static final int STARTING_HP = 60;
  public static final int DAMAGE = 20;
  public static final int MAX_QUESTIONS = 5;

  private final int preparationPoints;
  private int playerHp = STARTING_HP;
  private int bossHp = STARTING_HP;
  private int answeredCount;
  private int correctCount;
  private boolean hintUsed;
  private boolean shieldUsed;
  private boolean shieldActive;

  /** Starts a battle without preparation skills. */
  public ExamBattle() {
    this(0);
  }

  /** Starts a battle with skills unlocked by this course's preparation points. */
  public ExamBattle(int preparationPoints) {
    if (preparationPoints < 0) {
      throw new IllegalArgumentException("Preparation points cannot be negative.");
    }
    this.preparationPoints = preparationPoints;
  }

  /** Applies one answer to the health and answer counts. */
  public void submitAnswer(boolean correct) {
    if (isFinished()) {
      throw new IllegalStateException("This battle has already ended.");
    }

    answeredCount++;
    if (correct) {
      bossHp -= DAMAGE;
      correctCount++;
    } else if (shieldActive) {
      shieldActive = false;
    } else {
      playerHp -= DAMAGE;
    }
    if (isFinished()) {
      shieldActive = false;
    }
  }

  /** Checks whether the hint is unlocked and unused. */
  public boolean canUseHint() {
    return !isFinished() && preparationPoints >= 1 && !hintUsed;
  }

  /** Uses the hint and returns one wrong option to disable. */
  public int useHint(int correctOption) {
    if (!canUseHint()) {
      throw new IllegalStateException("Hint is not available.");
    }
    if (correctOption < 0 || correctOption > 3) {
      throw new IllegalArgumentException("The answer must be between 0 and 3.");
    }
    hintUsed = true;
    // All exam questions have four options.
    return correctOption == 0 ? 1 : 0;
  }

  /** Checks whether the shield is unlocked and unused. */
  public boolean canUseShield() {
    return !isFinished() && preparationPoints >= 2 && !shieldUsed;
  }

  /** Arms a shield for the next wrong answer. */
  public void useShield() {
    if (!canUseShield()) {
      throw new IllegalStateException("Shield is not available.");
    }
    shieldUsed = true;
    shieldActive = true;
  }

  public boolean isShieldActive() {
    return shieldActive;
  }

  public boolean isHintUsed() {
    return hintUsed;
  }

  public boolean isShieldUsed() {
    return shieldUsed;
  }

  public boolean isFinished() {
    return bossHp == 0 || playerHp == 0 || answeredCount >= MAX_QUESTIONS;
  }

  /** Checks whether the monster has been defeated. */
  public boolean hasWon() {
    return bossHp == 0;
  }

  public int getPlayerHp() {
    return playerHp;
  }

  public int getBossHp() {
    return bossHp;
  }

  public int getAnsweredCount() {
    return answeredCount;
  }

  public int getCorrectCount() {
    return correctCount;
  }
}

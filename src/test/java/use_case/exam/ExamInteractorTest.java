package use_case.exam;

import static org.junit.jupiter.api.Assertions.*;
import static use_case.exam.ExamInputData.Action;

import data_access.FileGameStateDataAccessObject;
import data_access.InMemoryMajorCatalog;
import entity.ExamResult;
import entity.GameDay;
import entity.Player;
import entity.Question;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.question.QuestionLoadException;
import use_case.question.QuestionPurpose;

class ExamInteractorTest implements ExamOutputBoundary {
  @TempDir Path directory;
  private FileGameStateDataAccessObject state;
  private ExamInteractor exam;
  private ExamOutputData data;
  private String error;

  @BeforeEach
  void setup() {
    state =
        new FileGameStateDataAccessObject(
            directory.resolve("save.json"),
            new GameDay(1, LocalDate.of(2025, 9, 2)),
            new Player(100, 100));
    state
        .getAcademicRecord()
        .confirmMajor(InMemoryMajorCatalog.predefined().findById("cs").orElseThrow());
    exam =
        new ExamInteractor(
            state,
            (topic, purpose, count) -> {
              assertEquals(QuestionPurpose.EXAM, purpose);
              assertEquals(5, count);
              return questions();
            },
            this);
  }

  private static List<Question> questions() {
    return IntStream.range(0, 5)
        .mapToObj(
            i ->
                new Question(
                    "q" + i,
                    "Question " + i,
                    List.of("Correct", "Wrong", "Also wrong", "Wrong too"),
                    0,
                    null))
        .collect(Collectors.toList());
  }

  private void act(Action action, int answer) {
    exam.execute(
        new ExamInputData(
            action,
            "CS101",
            data == null ? "" : data.attemptId,
            data == null ? 0 : data.questionIndex,
            answer,
            true));
  }

  private void start() {
    act(Action.SELECT, -1);
    act(Action.START, -1);
  }

  @Test
  void winRecordsResultAndCannotRestart() {
    start();
    assertEquals(60, state.getPlayer().getEnergy());
    for (int i = 0; i < 3; i++) {
      act(Action.ANSWER, 0);
      act(Action.NEXT, -1);
    }
    assertEquals(ExamOutputData.Stage.RESULT, data.stage);
    assertEquals(100, data.result.score);
    assertNotNull(state.getAcademicRecord().getCourseProgress().get("CS101").getExamResult());
    act(Action.START, -1);
    assertEquals(60, state.getPlayer().getEnergy());
  }

  @Test
  void failureIsRecordedBeforeLeavingFinalFeedback() {
    start();
    for (int i = 0; i < 3; i++) {
      act(Action.ANSWER, 1);
      if (i < 2) {
        act(Action.NEXT, -1);
      }
    }
    assertFalse(data.result.won);
    assertNotNull(state.getAcademicRecord().getCourseProgress().get("CS101").getExamResult());
    act(Action.LEAVE, -1);
    assertEquals(ExamOutputData.Stage.LEFT, data.stage);
    assertFalse(state.hasActiveActivity());
  }

  @Test
  void blankAndRepeatedAnswersDoNotCauseExtraDamage() {
    start();
    act(Action.ANSWER, -1);
    assertNotNull(error);
    assertEquals(60, data.playerHp);
    act(Action.ANSWER, 1);
    act(Action.ANSWER, 1);
    assertEquals(40, data.playerHp);
  }

  @Test
  void apiFailureDoesNotChargeOrLockState() {
    exam =
        new ExamInteractor(
            state,
            (topic, purpose, count) -> {
              throw new QuestionLoadException("offline");
            },
            this);
    start();
    assertEquals("offline", error);
    assertEquals(100, state.getPlayer().getEnergy());
    assertFalse(state.hasActiveActivity());
  }

  @Test
  void cancellationKeepsEnergyCostButNoGrade() {
    start();
    act(Action.LEAVE, -1);
    assertEquals(60, state.getPlayer().getEnergy());
    assertNull(state.getAcademicRecord().getCourseProgress().get("CS101").getExamResult());
    start();
    assertEquals(20, state.getPlayer().getEnergy());
  }

  @Test
  void coursePreparationUnlocksBothSkills() throws Exception {
    state.startChallenge("CS101", "class", 20);
    state.completeChallenge("CS101", "class", new entity.ChallengeResult(2, 3));
    start();
    act(Action.HINT, -1);
    assertEquals(1, data.eliminatedOption);
    act(Action.SHIELD, -1);
    act(Action.ANSWER, 2);
    assertEquals(60, data.playerHp);
    assertFalse(data.shieldActive);
  }

  @ParameterizedTest
  @MethodSource("invalidQuestionSets")
  void invalidQuestionsDoNotChargeOrLockActivity(List<Question> response) {
    exam = new ExamInteractor(state, (topic, purpose, count) -> response, this);
    start();
    assertNotNull(error);
    assertEquals(ExamOutputData.Stage.CONFIRM, data.stage);
    assertEquals(100, state.getPlayer().getEnergy());
    assertFalse(state.hasActiveActivity());
    assertNull(state.getAcademicRecord().getCourseProgress().get("CS101").getExamResult());
  }

  private static Stream<List<Question>> invalidQuestionSets() {
    List<Question> nullEntry = new ArrayList<>(questions());
    nullEntry.set(4, null);
    List<Question> threeOptions = new ArrayList<>(questions());
    threeOptions.set(4, new Question("three", "Three options", List.of("A", "B", "C"), 0, null));
    return Stream.of(
        null,
        questions().subList(0, 4),
        Collections.nCopies(5, questions().get(0)),
        nullEntry,
        threeOptions);
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void staleActionsDoNotChangeTheCurrentQuestion(boolean previousAttempt) throws Exception {
    state.startChallenge("CS101", "class", 20);
    state.completeChallenge("CS101", "class", new entity.ChallengeResult(2, 3));
    start();
    ExamOutputData stale = data;
    if (previousAttempt) {
      act(Action.LEAVE, -1);
      start();
    } else {
      act(Action.ANSWER, 0);
      act(Action.NEXT, -1);
    }
    for (Action action : List.of(Action.ANSWER, Action.NEXT, Action.HINT, Action.SHIELD)) {
      exam.execute(
          new ExamInputData(action, "CS101", stale.attemptId, stale.questionIndex, 0, true));
    }
    assertEquals(previousAttempt ? 0 : 1, data.questionIndex);
    assertEquals(previousAttempt ? 60 : 40, data.bossHp);
    assertEquals(previousAttempt ? 0 : 40, data.energy);
    assertEquals(60, data.playerHp);
    assertEquals(ExamOutputData.Stage.QUESTION, data.stage);
    assertEquals(-1, data.eliminatedOption);
    assertTrue(data.hintAvailable);
    assertTrue(data.shieldAvailable);
    assertFalse(data.shieldActive);
  }

  @Test
  void failedResultRecordingCanBeRetriedWithoutRecordingTwice() {
    AtomicInteger attempts = new AtomicInteger();
    state =
        new FileGameStateDataAccessObject(
            directory.resolve("retry.json"),
            new GameDay(1, LocalDate.of(2025, 9, 2)),
            new Player(100, 100)) {
          @Override
          public synchronized void completeExam(
              String courseId, String attemptId, ExamResult result) {
            if (attempts.incrementAndGet() == 1) {
              throw new IllegalStateException("Record unavailable");
            }
            super.completeExam(courseId, attemptId, result);
          }
        };
    state
        .getAcademicRecord()
        .confirmMajor(InMemoryMajorCatalog.predefined().findById("cs").orElseThrow());
    exam = new ExamInteractor(state, (topic, purpose, count) -> questions(), this);
    start();
    for (int i = 0; i < 3; i++) {
      act(Action.ANSWER, 0);
      if (i < 2) {
        act(Action.NEXT, -1);
      }
    }
    assertEquals("Record unavailable", error);
    assertTrue(data.finished);
    assertTrue(state.hasActiveActivity());
    assertNull(state.getAcademicRecord().getCourseProgress().get("CS101").getExamResult());
    act(Action.NEXT, -1);
    ExamResult recorded =
        state.getAcademicRecord().getCourseProgress().get("CS101").getExamResult();
    assertNotNull(recorded);
    assertTrue(recorded.hasWon());
    assertFalse(state.hasActiveActivity());
    assertEquals(ExamOutputData.Stage.RESULT, data.stage);
    act(Action.NEXT, -1);
    assertEquals(2, attempts.get());
    assertEquals(60, state.getPlayer().getEnergy());
    assertSame(
        recorded, state.getAcademicRecord().getCourseProgress().get("CS101").getExamResult());
  }

  @Override
  public void present(ExamOutputData next) {
    data = next;
  }

  @Override
  public void presentError(String message) {
    error = message;
  }
}

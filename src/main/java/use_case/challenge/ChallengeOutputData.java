package use_case.challenge;

import java.util.List;
import java.util.Optional;

/** Question output omits the correct answer until feedback is requested. */
public final class ChallengeOutputData {
    public enum Stage { COURSES, CONFIRM, QUESTION, FEEDBACK, RESULT, LEFT }

    public static final class CourseSummary {
        public final String id;
        public final String name;
        public final Optional<Integer> preparationPoints;

        CourseSummary(String id, String name, Optional<Integer> preparationPoints) {
            this.id = id;
            this.name = name;
            this.preparationPoints = preparationPoints;
        }
    }

    public static final class ResultSummary {
        public final int correctCount;
        public final int questionCount;
        public final int preparationPoints;

        ResultSummary(int correctCount, int questionCount, int preparationPoints) {
            this.correctCount = correctCount;
            this.questionCount = questionCount;
            this.preparationPoints = preparationPoints;
        }
    }

    public final Stage stage;
    public final int energy;
    public final List<CourseSummary> courses;
    public final String courseId;
    public final String courseName;
    public final String attemptId;
    public final int questionIndex;
    public final int questionCount;
    public final int energyCost;
    public final String questionText;
    public final List<String> options;
    public final String feedback;
    public final ResultSummary result;

    ChallengeOutputData(Stage stage, int energy, List<CourseSummary> courses, String courseId, String courseName,
                        String attemptId, int questionIndex, int questionCount, int energyCost,
                        String questionText, List<String> options, String feedback, ResultSummary result) {
        this.stage = stage;
        this.energy = energy;
        this.courses = List.copyOf(courses);
        this.courseId = courseId;
        this.courseName = courseName;
        this.attemptId = attemptId;
        this.questionIndex = questionIndex;
        this.questionCount = questionCount;
        this.energyCost = energyCost;
        this.questionText = questionText;
        this.options = List.copyOf(options);
        this.feedback = feedback;
        this.result = result;
    }
}

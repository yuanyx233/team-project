package data_access.question;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import use_case.question.QuestionPurpose;
import use_case.question.QuestionTopic;

/** Remote row references only: no question text, answers, cache or offline bank. */
final class MmluSelection {
    final String subject;
    final int offset;
    final int maxQuestions;
    final List<Integer> rows;

    private MmluSelection(String subject, QuestionPurpose purpose, int[] practice, int[] exam) {
        this.subject = subject;
        offset = purpose == QuestionPurpose.PRACTICE ? 0 : 50;
        maxQuestions = purpose == QuestionPurpose.PRACTICE ? 3 : 5;
        int[] selected = purpose == QuestionPurpose.PRACTICE ? practice : exam;
        rows = Arrays.stream(selected).boxed().collect(Collectors.toUnmodifiableList());
    }

    List<Integer> rowsForDay(int dayNumber, int count) {
        if (dayNumber < 1) {
            throw new IllegalArgumentException("Game day must be at least 1");
        }
        // Advance by one full set so consecutive days have no questions in common.
        int start = (int) ((dayNumber - 1L) * maxQuestions % rows.size());
        return IntStream.range(0, count).mapToObj(index -> rows.get((start + index) % rows.size()))
                .collect(Collectors.toUnmodifiableList());
    }

    static MmluSelection forCourse(QuestionTopic topic, QuestionPurpose purpose) {
        switch (topic) {
            case PROGRAMMING_FOUNDATION:
                return new MmluSelection("high_school_computer_science", purpose,
                        new int[]{1, 21, 29, 15, 22, 35, 37, 0, 24, 47},
                        new int[]{59, 60, 72, 65, 83, 51, 68, 80, 88, 90, 92, 87, 75, 54, 62, 95});
            case SOFTWARE_DESIGN:
                return new MmluSelection("high_school_computer_science", purpose,
                        new int[]{4, 20, 34, 12, 13, 26, 32, 43, 48, 40},
                        new int[]{57, 63, 93, 69, 71, 56, 74, 77, 66, 58, 94, 78, 52, 89, 82, 91});
            case CELL_BIOLOGY:
                return new MmluSelection("high_school_biology", purpose,
                        new int[]{5, 18, 19, 2, 25, 27, 44, 47, 17, 23},
                        new int[]{62, 67, 97, 84, 99, 52, 54, 77, 83, 86, 89, 95, 78, 66, 61, 65});
            case ECOLOGY:
                return new MmluSelection("high_school_biology", purpose,
                        new int[]{8, 21, 26, 13, 33, 34, 45, 49, 0, 4},
                        new int[]{64, 82, 91, 79, 88, 55, 63, 80, 90, 98, 50, 51, 53, 76, 81, 96});
            case WORLD_HISTORY:
                return new MmluSelection("high_school_world_history", purpose,
                        new int[]{15, 23, 49, 0, 3, 13, 16, 36, 43, 29},
                        new int[]{53, 57, 88, 62, 68, 50, 60, 71, 76, 81, 84, 87, 92, 95, 98, 82});
            case HISTORICAL_PERSPECTIVE:
                return new MmluSelection("high_school_world_history", purpose,
                        new int[]{5, 38, 41, 6, 10, 17, 25, 31, 33, 34},
                        new int[]{59, 58, 65, 79, 97, 61, 63, 66, 67, 69, 74, 77, 80, 72, 83, 91});
            default:
                throw new IllegalArgumentException("Unsupported course topic");
        }
    }
}

package entity;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ExamResultTest {
    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void finishedResultKeepsSkillUsage(boolean hint, boolean shield) {
        ExamBattle battle = new ExamBattle(2);
        if (hint) {
            battle.useHint(0);
        }
        if (shield) {
            battle.useShield();
        }
        for (int i = 0; i < 3; i++) {
            battle.submitAnswer(true);
        }
        ExamResult result = new ExamResult(battle);
        assertEquals(Boolean.valueOf(hint), result.getHintUsed());
        assertEquals(Boolean.valueOf(shield), result.getShieldUsed());
        assertFalse(battle.isShieldActive());
    }

    @org.junit.jupiter.api.Test
    void oldResultHasUnknownSkillUsage() {
        ExamResult result = new ExamResult(3, 3, true);
        assertNull(result.getHintUsed());
        assertNull(result.getShieldUsed());
    }

    @org.junit.jupiter.api.Test
    void moreThanFourWrongAnswersCannotBeSaved() {
        assertThrows(IllegalArgumentException.class, () -> new ExamResult(0, 5, false));
    }

    @ParameterizedTest
    @CsvSource({
        "TTT,   3, 3, 100, A, true",
        "TFTT,  4, 3, 75,  B, true",
        "TFTFT, 5, 3, 60,  C, true",
        "FFF,   3, 0, 0,   F, false",
        "TFFF,  4, 1, 25,  F, false",
        "TFTFF, 5, 2, 40,  F, false"
    })
    void finishedBattleProducesResult(String answers, int answered, int correct,
                                      double score, String grade, boolean won) {
        ExamBattle battle = new ExamBattle();
        for (char answer : answers.toCharArray()) {
            battle.submitAnswer(answer == 'T');
        }

        ExamResult result = new ExamResult(battle);
        assertEquals(answered, result.getAnsweredCount());
        assertEquals(correct, result.getCorrectCount());
        assertEquals(score, result.getScore(), 0.001);
        assertEquals(grade, result.getGrade());
        assertEquals(won, result.hasWon());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 2})
    void unfinishedBattleHasNoResult(int answered) {
        ExamBattle battle = new ExamBattle();
        for (int i = 0; i < answered; i++) {
            battle.submitAnswer(true);
        }
        assertThrows(IllegalStateException.class, () -> new ExamResult(battle));
    }
}

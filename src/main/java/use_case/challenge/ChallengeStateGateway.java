package use_case.challenge;

import entity.ChallengeResult;

/**
 * Shared-state integration port; see GitHub issues #9 and #10.
 * Mutations must be atomic, attempt-ID-idempotent, and leave state unchanged on failure.
 * Implementations adapt the current Player and academic record from the shared state owner.
 */
public interface ChallengeStateGateway {
  ChallengeSnapshot loadOverview() throws ChallengeStateException;

  /** Starts a challenge with the currently reported game day. */
  default ChallengeSnapshot startChallenge(String courseId, String attemptId, int energyCost)
      throws ChallengeStateException {
    return startChallenge(courseId, attemptId, energyCost, loadOverview().getDayNumber());
  }

  /** Rechecks the day, enrolment, completion, energy and activity lock before charging. */
  ChallengeSnapshot startChallenge(String courseId, String attemptId, int energyCost, int dayNumber)
      throws ChallengeStateException;

  /**
   * Records completion and points once, preserves exam progress, and releases the activity lock.
   */
  ChallengeSnapshot completeChallenge(String courseId, String attemptId, ChallengeResult result)
      throws ChallengeStateException;

  /** Releases the matching attempt lock without a refund or any academic reward. */
  ChallengeSnapshot abandonChallenge(String attemptId) throws ChallengeStateException;
}

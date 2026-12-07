package use_case.exam;

/** Receives exam state and errors for presentation. */
public interface ExamOutputBoundary {
  /** Presents the current exam state. */
  void present(ExamOutputData data);

  /** Shows why an exam action could not finish. */
  void presentError(String message);
}

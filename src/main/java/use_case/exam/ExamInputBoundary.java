package use_case.exam;

/** Accepts actions for the exam workflow. */
public interface ExamInputBoundary {
  /** Processes one exam action. */
  void execute(ExamInputData input);
}

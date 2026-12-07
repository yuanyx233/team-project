package use_case.choose_major;

public final class ChooseMajorInputData {
  private final String majorId;

  public ChooseMajorInputData(String majorId) {
    this.majorId = majorId;
  }

  public String getMajorId() {
    return majorId;
  }
}

package edu.swtesting.registration.model;

/** A registration. Its status moves from APPROVED to DROPPED and never back. */
public class Registration {

    public enum Status { APPROVED, DROPPED }

    private final String registrationId;
    private final String studentId;
    private final String studentName;
    private final String courseCode;
    private final int totalCreditHours;
    private final int maxCreditHours;
    private Status status = Status.APPROVED;

    public Registration(String registrationId, String studentId, String studentName,
                        String courseCode, int totalCreditHours, int maxCreditHours) {
        this.registrationId = registrationId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseCode = courseCode;
        this.totalCreditHours = totalCreditHours;
        this.maxCreditHours = maxCreditHours;
    }

    public String getRegistrationId() { return registrationId; }
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getCourseCode() { return courseCode; }
    public int getTotalCreditHours() { return totalCreditHours; }
    public int getMaxCreditHours() { return maxCreditHours; }
    public Status getStatus() { return status; }

    public void drop() { status = Status.DROPPED; }
}

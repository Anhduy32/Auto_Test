package QLHVmodels;

public class CourseData {
    private String courseName;
    private String courseDescription;
    private String imageFile;
    private String expectedMessage;

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getCourseDescription() { return courseDescription; }
    public void setCourseDescription(String courseDescription) { this.courseDescription = courseDescription; }


    public String getImageFile() { return imageFile; }
    public void setImageFile(String imageFile) { this.imageFile = imageFile; }

    public String getExpectedMessage() { return expectedMessage; }
    public void setExpectedMessage(String expectedMessage) { this.expectedMessage = expectedMessage; }
    
    private String studentCode;

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }
}
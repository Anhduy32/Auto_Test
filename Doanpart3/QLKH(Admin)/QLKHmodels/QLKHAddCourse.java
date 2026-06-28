package QLKHmodels;

public class QLKHAddCourse {
    private String courseName;
    private String courseDescription;
    private String imageFile;
    private String expectedMessage;

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getCourseDescription() { return courseDescription; }
    public void setCourseDescription(String courseDescription) { this.courseDescription = courseDescription; }

    // THÊM 2 HÀM NÀY
    public String getImageFile() { return imageFile; }
    public void setImageFile(String imageFile) { this.imageFile = imageFile; }

    public String getExpectedMessage() { return expectedMessage; }
    public void setExpectedMessage(String expectedMessage) { this.expectedMessage = expectedMessage; }
}
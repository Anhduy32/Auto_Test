package QLHVmodels;

import java.io.Serializable;

public class StudentData implements Serializable {
    private String studentId;
    private String fullName;
    private String emailPrefix;
    private String phone;
    private String dob;
    private String address;
    private String sex; // Thêm trường giới tính

    // Bắt buộc phải có hàm tạo rỗng cho Jackson
    public StudentData() {}

    // Getter và Setter cho tất cả các trường
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmailPrefix() { return emailPrefix; }
    public void setEmailPrefix(String emailPrefix) { this.emailPrefix = emailPrefix; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }
}
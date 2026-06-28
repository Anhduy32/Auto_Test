package QLKHmodels; // Đã đổi sang QLKH

import java.io.Serializable;

public class QLKHForumData implements Serializable {
    private String forumName;
    private String description;
    private String imagePath; 

    public QLKHForumData() {}

    public String getForumName() { return forumName; }
    public void setForumName(String forumName) { this.forumName = forumName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
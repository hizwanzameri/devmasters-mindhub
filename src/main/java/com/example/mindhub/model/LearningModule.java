package com.example.mindhub.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class LearningModule {
    private int id;

    @NotBlank(message = "Enter a title.")
    @Size(max = 100, message = "Title must not exceed 100 characters.")
    private String title;

    @NotBlank(message = "Enter a description.")
    @Size(max = 300, message = "Description must not exceed 300 characters.")
    private String description;

    @NotBlank(message = "Select a category.")
    @Pattern(regexp = "|Video|Quiz|Article|Comic", message = "Select a valid category.")
    private String category;

    // Video link for the Video category, text for the other categories
    @NotBlank(message = "Enter the module content.")
    private String content;

    @NotBlank(message = "Select a status.")
    @Pattern(regexp = "|Active|Hidden", message = "Select a valid status.")
    private String status;

    private byte[] image;
    private String imageType;
    private int views;
    private int likes;
    private int dislikes;

    public LearningModule() {
    }

    public LearningModule(String title, String description, String category, String content, String status) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.content = content;
        this.status = status;
    }

    public boolean isActive() {
        return "Active".equals(status);
    }

    public boolean isVideo() {
        return "Video".equals(category);
    }

    public boolean isImageUploaded() {
        return image != null;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public byte[] getImage() {
        return image;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }

    public String getImageType() {
        return imageType;
    }

    public void setImageType(String imageType) {
        this.imageType = imageType;
    }

    public int getViews() {
        return views;
    }

    public void setViews(int views) {
        this.views = views;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public int getDislikes() {
        return dislikes;
    }

    public void setDislikes(int dislikes) {
        this.dislikes = dislikes;
    }
}

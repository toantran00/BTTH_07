package vn.iotstar.model;

import jakarta.validation.constraints.NotBlank;

public class CategoryModel {
    private Long id;
    @NotBlank(message = "Category name is required")
    private String name;
    private Boolean isEdit = false; // Mặc định là false (thêm mới)

    // Constructors
    public CategoryModel() {
    }

    public CategoryModel(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getIsEdit() {
        return isEdit;
    }

    public void setIsEdit(Boolean isEdit) {
        this.isEdit = isEdit;
    }
}
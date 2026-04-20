package com.complaint.system.dto;

import com.complaint.system.model.Complaint.Category;
import com.complaint.system.model.Complaint.Priority;
import com.complaint.system.model.Complaint.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComplaintDto {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Category is required")
    private Category category;

    private Priority priority = Priority.MEDIUM;

    private Status status;

    private String adminResponse;
}

package com.divami.userexpensetracker.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Expense data transfer object")
public class ExpenseDTO {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated expense ID — do not send in POST/PUT")
    @JsonProperty(access = Access.READ_ONLY)
    private Long id;

    @Schema(description = "Description of the expense", example = "Grocery shopping", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(description = "Amount spent", example = "150.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double amount;

    @Schema(description = "ID of the user who owns this expense", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Name of the user — returned in response only, do not send in POST/PUT")
    @JsonProperty(access = Access.READ_ONLY)
    private String userName;

    @Schema(description = "List of category IDs to associate with this expense", example = "[1, 2]")
    private List<Long> categoryIds;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "List of category names — returned in response only, do not send in POST/PUT")
    @JsonProperty(access = Access.READ_ONLY)
    private List<String> categoryNames;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public List<Long> getCategoryIds() { return categoryIds; }
    public void setCategoryIds(List<Long> categoryIds) { this.categoryIds = categoryIds; }

    public List<String> getCategoryNames() { return categoryNames; }
    public void setCategoryNames(List<String> categoryNames) { this.categoryNames = categoryNames; }
}

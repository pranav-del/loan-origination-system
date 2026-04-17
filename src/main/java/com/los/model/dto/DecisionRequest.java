package com.los.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DecisionRequest {

    @NotBlank(message = "Decision is required")
    @Pattern(regexp = "APPROVE|REJECT", message = "Decision must be APPROVE or REJECT")
    private String decision;
}

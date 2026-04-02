package com.finance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleUpdateRequest {

    @NotNull(message = "Roles are required")
    private Set<String> roles;
}

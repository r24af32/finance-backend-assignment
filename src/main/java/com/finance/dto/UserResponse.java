package com.finance.dto;

import lombok.*;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String status;
    private Set<String> roles;
    private Long createdAt;
    private Long updatedAt;
}

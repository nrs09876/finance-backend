package com.finance.backend.dto;

import com.finance.backend.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

public class UserDto {

    @Data
    public static class Response {
        private Long id;
        private String username;
        private String email;
        private Role role;
        private boolean active;
        private LocalDateTime createdAt;
    }

    @Data
    public static class UpdateRoleRequest {
        @NotNull(message = "Role is required")
        private Role role;
    }

    @Data
    public static class UpdateStatusRequest {
        @NotNull(message = "Active status is required")
        private Boolean active;
    }
}

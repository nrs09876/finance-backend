package com.finance.backend.controller;

import com.finance.backend.dto.ApiResponse;
import com.finance.backend.dto.UserDto;
import com.finance.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** GET /api/users — ADMIN only */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserDto.Response>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers(pageable)));
    }

    /** GET /api/users/{id} — ADMIN only */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto.Response>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(id)));
    }

    /** PATCH /api/users/{id}/role — ADMIN only */
    @PatchMapping("/{id}/role")
    public ResponseEntity<ApiResponse<UserDto.Response>> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UserDto.UpdateRoleRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Role updated", userService.updateRole(id, request)));
    }

    /** PATCH /api/users/{id}/status — ADMIN only */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<UserDto.Response>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserDto.UpdateStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", userService.updateStatus(id, request)));
    }

    /** DELETE /api/users/{id} — ADMIN only (soft deactivate) */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deactivated", null));
    }
}

package com.finance.backend.service;

import com.finance.backend.dto.UserDto;
import com.finance.backend.entity.User;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Page<UserDto.Response> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toResponse);
    }

    public UserDto.Response getUserById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public UserDto.Response updateRole(Long id, UserDto.UpdateRoleRequest request) {
        User user = findById(id);
        user.setRole(request.getRole());
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserDto.Response updateStatus(Long id, UserDto.UpdateStatusRequest request) {
        User user = findById(id);
        user.setActive(request.getActive());
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findById(id);
        user.setActive(false);   // soft deactivate instead of hard delete
        userRepository.save(user);
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    private UserDto.Response toResponse(User u) {
        UserDto.Response r = new UserDto.Response();
        r.setId(u.getId());
        r.setUsername(u.getUsername());
        r.setEmail(u.getEmail());
        r.setRole(u.getRole());
        r.setActive(u.isActive());
        r.setCreatedAt(u.getCreatedAt());
        return r;
    }
}

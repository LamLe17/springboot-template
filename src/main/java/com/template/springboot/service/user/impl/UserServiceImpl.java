package com.template.springboot.service.user.impl;

import com.template.springboot.dto.request.user.CreateUserRequest;
import com.template.springboot.dto.request.user.UpdateUserRequest;
import com.template.springboot.dto.response.PageResponse;
import com.template.springboot.dto.response.UserResponse;
import com.template.springboot.entity.User;
import com.template.springboot.exception.AppException;
import com.template.springboot.exception.ErrorCode;
import com.template.springboot.mapper.UserMapper;
import com.template.springboot.repository.UserRepository;
import com.template.springboot.security.UserPrincipal;
import com.template.springboot.service.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = findUserById(id);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        UserPrincipal principal = getCurrentPrincipal();
        User user = findUserById(principal.getId());
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(Pageable pageable) {
        Page<UserResponse> page = userRepository.findAll(pageable)
                .map(userMapper::toResponse);
        return PageResponse.of(page);
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        user = userRepository.save(user);
        log.info("Admin created user: {}", user.getUsername());
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findUserById(id);
        userMapper.updateEntity(request, user);
        user = userRepository.save(user);
        log.info("User updated: {}", user.getUsername());
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = findUserById(id);
        userRepository.delete(user);
        log.info("User deleted: {}", id);
    }

    @Override
    @Transactional
    public UserResponse toggleUserStatus(Long id) {
        User user = findUserById(id);
        user.setEnabled(!user.isEnabled());
        user = userRepository.save(user);
        log.info("User {} status toggled to: {}", user.getUsername(), user.isEnabled());
        return userMapper.toResponse(user);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND,
                        "User not found with id: " + id));
    }

    private UserPrincipal getCurrentPrincipal() {
        return (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }
}

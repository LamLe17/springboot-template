package com.template.springboot.service.user;

import com.template.springboot.dto.request.user.CreateUserRequest;
import com.template.springboot.dto.request.user.UpdateUserRequest;
import com.template.springboot.dto.response.PageResponse;
import com.template.springboot.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse getUserById(Long id);

    UserResponse getCurrentUser();

    PageResponse<UserResponse> getAllUsers(Pageable pageable);

    UserResponse createUser(CreateUserRequest request);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void deleteUser(Long id);

    UserResponse toggleUserStatus(Long id);
}

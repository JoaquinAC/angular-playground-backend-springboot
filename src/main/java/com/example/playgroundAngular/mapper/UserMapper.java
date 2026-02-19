package com.example.playgroundAngular.mapper;

import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.dto.UserResponse;

public class UserMapper {
    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                user.getCreatedAt()
        );
    }
}

package com.example.taskman.user;

import com.example.taskman.common.cache.CacheNames;
import com.example.taskman.common.exception.ApiException;
import com.example.taskman.user.dto.UpdateUserRequest;
import com.example.taskman.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Cacheable(value = CacheNames.USERS, key = "#id")
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return userMapper.toResponse(getOrThrow(id));
    }

    @CacheEvict(value = CacheNames.USERS, key = "#userId")
    @Transactional
    public UserResponse update(Long userId, UpdateUserRequest req) {
        User user = getOrThrow(userId);
        if (req.fullName() != null) user.setFullName(req.fullName());
        if (req.avatarUrl() != null) user.setAvatarUrl(req.avatarUrl());
        return userMapper.toResponse(userRepository.save(user));
    }

    public User getOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User not found"));
    }
}

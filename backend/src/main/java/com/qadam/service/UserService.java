package com.qadam.service;

import com.qadam.dto.AuthDtos.UpdateProfileRequest;
import com.qadam.dto.AuthDtos.UserDto;
import com.qadam.entity.User;
import com.qadam.exception.ApiException;
import com.qadam.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    @Transactional(readOnly = true)
    public UserDto me(Long userId) {
        return Mapper.user(load(userId));
    }

    @Transactional
    public UserDto update(Long userId, UpdateProfileRequest r) {
        User u = load(userId);
        u.setFirstName(r.firstName().trim());
        u.setLastName(r.lastName().trim());
        u.setAge(r.age());
        u.setCity(r.city() == null || r.city().isBlank() ? null : r.city().trim());
        u.setEducationLevel(r.educationLevel());
        u.setLanguage(LangUtil.normalize(r.language()));
        return Mapper.user(u);
    }

    private User load(Long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
    }
}

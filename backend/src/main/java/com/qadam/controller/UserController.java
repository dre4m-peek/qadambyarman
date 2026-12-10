package com.qadam.controller;

import com.qadam.dto.AuthDtos.UpdateProfileRequest;
import com.qadam.dto.AuthDtos.UserDto;
import com.qadam.dto.OtherDtos.DashboardDto;
import com.qadam.security.AuthPrincipal;
import com.qadam.service.DashboardService;
import com.qadam.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final UserService users;
    private final DashboardService dashboard;

    public UserController(UserService users, DashboardService dashboard) {
        this.users = users;
        this.dashboard = dashboard;
    }

    @GetMapping
    public UserDto me(@AuthenticationPrincipal AuthPrincipal me) {
        return users.me(me.id());
    }

    @PutMapping
    public UserDto update(@AuthenticationPrincipal AuthPrincipal me, @Valid @RequestBody UpdateProfileRequest request) {
        return users.update(me.id(), request);
    }

    @GetMapping("/dashboard")
    public DashboardDto dashboard(@AuthenticationPrincipal AuthPrincipal me,
                                  @RequestParam(defaultValue = "kk") String lang) {
        return dashboard.dashboard(me.id(), lang);
    }
}

package com.qadam.controller;

import com.qadam.dto.OtherDtos.AdminStats;
import com.qadam.dto.OtherDtos.AdminUser;
import com.qadam.dto.OtherDtos.EnabledRequest;
import com.qadam.dto.OtherDtos.ProfessionAdminDto;
import com.qadam.dto.OtherDtos.ProfessionRequest;
import com.qadam.security.AuthPrincipal;
import com.qadam.service.AdminService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Administrator API. SecurityConfig lets only ROLE_ADMIN reach "/api/admin/**", whatever the frontend shows. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService admin;

    public AdminController(AdminService admin) {
        this.admin = admin;
    }

    @GetMapping("/stats")
    public AdminStats stats(@RequestParam(defaultValue = "kk") String lang) {
        return admin.stats(lang);
    }

    @GetMapping("/users")
    public List<AdminUser> users() {
        return admin.users();
    }

    @PutMapping("/users/{id}/enabled")
    public void setEnabled(@AuthenticationPrincipal AuthPrincipal me, @PathVariable Long id,
                           @Valid @RequestBody EnabledRequest request) {
        admin.setEnabled(me.id(), id, request.enabled());
    }

    @GetMapping("/professions/{id}")
    public ProfessionAdminDto profession(@PathVariable Long id) {
        return admin.profession(id);
    }

    @PostMapping("/professions")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> create(@Valid @RequestBody ProfessionRequest request) {
        return Map.of("id", admin.createProfession(request));
    }

    @PutMapping("/professions/{id}")
    public void update(@PathVariable Long id, @Valid @RequestBody ProfessionRequest request) {
        admin.updateProfession(id, request);
    }

    @DeleteMapping("/professions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        admin.deleteProfession(id);
    }
}

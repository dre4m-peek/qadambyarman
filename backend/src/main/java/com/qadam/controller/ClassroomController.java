package com.qadam.controller;

import com.qadam.dto.ClassroomDtos.ClassSummaryDto;
import com.qadam.dto.ClassroomDtos.ClassroomDto;
import com.qadam.dto.ClassroomDtos.CreateClassRequest;
import com.qadam.dto.ClassroomDtos.JoinClassRequest;
import com.qadam.dto.ClassroomDtos.JoinedClassDto;
import com.qadam.security.AuthPrincipal;
import com.qadam.service.ClassroomService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * /api/teacher/**  - only ROLE_TEACHER (see SecurityConfig): create a class, see its anonymous summary.
 * /api/classes/**  - any logged-in student: join a class by code, see or leave own classes.
 */
@RestController
public class ClassroomController {

    private final ClassroomService service;

    public ClassroomController(ClassroomService service) {
        this.service = service;
    }

    @GetMapping("/api/teacher/classes")
    public List<ClassroomDto> myClasses(@AuthenticationPrincipal AuthPrincipal me) {
        return service.myClasses(me.id());
    }

    @PostMapping("/api/teacher/classes")
    @ResponseStatus(HttpStatus.CREATED)
    public ClassroomDto create(@AuthenticationPrincipal AuthPrincipal me, @Valid @RequestBody CreateClassRequest r) {
        return service.create(me.id(), r.name());
    }

    @GetMapping("/api/teacher/classes/{id}/summary")
    public ClassSummaryDto summary(@AuthenticationPrincipal AuthPrincipal me, @PathVariable Long id,
                                   @RequestParam(defaultValue = "kk") String lang) {
        return service.summary(me.id(), id, lang);
    }

    @DeleteMapping("/api/teacher/classes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthPrincipal me, @PathVariable Long id) {
        service.delete(me.id(), id);
    }

    @PostMapping("/api/classes/join")
    public JoinedClassDto join(@AuthenticationPrincipal AuthPrincipal me, @Valid @RequestBody JoinClassRequest r) {
        return service.join(me.id(), r.code());
    }

    @GetMapping("/api/classes/mine")
    public List<JoinedClassDto> mine(@AuthenticationPrincipal AuthPrincipal me) {
        return service.joinedClasses(me.id());
    }

    @DeleteMapping("/api/classes/{id}/leave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leave(@AuthenticationPrincipal AuthPrincipal me, @PathVariable Long id) {
        service.leave(me.id(), id);
    }
}

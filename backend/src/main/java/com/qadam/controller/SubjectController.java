package com.qadam.controller;

import com.qadam.dto.SubjectDtos.SubjectDto;
import com.qadam.dto.SubjectDtos.SubjectMatchRequest;
import com.qadam.dto.SubjectDtos.SubjectMatchResult;
import com.qadam.service.SubjectService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Public (no login): professions by ЕНТ subjects. */
@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private final SubjectService subjects;

    public SubjectController(SubjectService subjects) {
        this.subjects = subjects;
    }

    @GetMapping
    public List<SubjectDto> list(@RequestParam(defaultValue = "kk") String lang) {
        return subjects.subjects(lang);
    }

    @PostMapping("/match")
    public SubjectMatchResult match(@Valid @RequestBody SubjectMatchRequest request,
                                    @RequestParam(defaultValue = "kk") String lang) {
        return subjects.match(request.subjects(), lang);
    }
}

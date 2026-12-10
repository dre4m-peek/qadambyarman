package com.qadam.controller;

import com.qadam.dto.AssessmentDtos.QuestionDto;
import com.qadam.dto.AssessmentDtos.ResultDto;
import com.qadam.dto.AssessmentDtos.ResultSummary;
import com.qadam.dto.AssessmentDtos.SubmitRequest;
import com.qadam.security.AuthPrincipal;
import com.qadam.service.AssessmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The career test (login required). */
@RestController
@RequestMapping("/api/assessment")
public class AssessmentController {

    private final AssessmentService assessments;

    public AssessmentController(AssessmentService assessments) {
        this.assessments = assessments;
    }

    @GetMapping("/questions")
    public List<QuestionDto> questions(@RequestParam(defaultValue = "kk") String lang) {
        return assessments.questions(lang);
    }

    @PostMapping("/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public ResultDto submit(@AuthenticationPrincipal AuthPrincipal me, @Valid @RequestBody SubmitRequest request,
                            @RequestParam(defaultValue = "kk") String lang) {
        return assessments.submit(me.id(), request, lang);
    }

    @GetMapping("/results")
    public List<ResultSummary> results(@AuthenticationPrincipal AuthPrincipal me,
                                       @RequestParam(defaultValue = "kk") String lang) {
        return assessments.history(me.id(), lang);
    }

    @GetMapping("/results/{id}")
    public ResultDto result(@AuthenticationPrincipal AuthPrincipal me, @PathVariable Long id,
                            @RequestParam(defaultValue = "kk") String lang) {
        return assessments.result(me.id(), id, lang);
    }
}

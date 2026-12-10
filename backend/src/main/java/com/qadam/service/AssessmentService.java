package com.qadam.service;

import com.qadam.dto.AssessmentDtos.AnswerRequest;
import com.qadam.dto.AssessmentDtos.DomainScoreDto;
import com.qadam.dto.AssessmentDtos.OptionDto;
import com.qadam.dto.AssessmentDtos.QuestionDto;
import com.qadam.dto.AssessmentDtos.RecommendationDto;
import com.qadam.dto.AssessmentDtos.ResultDto;
import com.qadam.dto.AssessmentDtos.ResultSummary;
import com.qadam.dto.AssessmentDtos.SubmitRequest;
import com.qadam.engine.CareerDomain;
import com.qadam.engine.Model.Answer;
import com.qadam.engine.Model.DomainScore;
import com.qadam.engine.Model.OptionDef;
import com.qadam.engine.Model.ProfessionProfile;
import com.qadam.engine.Model.QuestionDef;
import com.qadam.engine.Model.Recommendation;
import com.qadam.engine.Model.Strength;
import com.qadam.engine.ReasonText;
import com.qadam.engine.RecommendationEngine;
import com.qadam.engine.ScoringEngine;
import com.qadam.entity.AnswerOption;
import com.qadam.entity.AssessmentResult;
import com.qadam.entity.Profession;
import com.qadam.entity.Question;
import com.qadam.entity.RecommendationRow;
import com.qadam.entity.ResultScore;
import com.qadam.entity.User;
import com.qadam.exception.ApiException;
import com.qadam.repository.AssessmentResultRepository;
import com.qadam.repository.ProfessionRepository;
import com.qadam.repository.QuestionRepository;
import com.qadam.repository.UserRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The career test: gives the questions, scores a submitted test with the Java engine
 * (com.qadam.engine), saves the result and the ranked professions, and reads old results.
 */
@Service
public class AssessmentService {

    static final int MAX_RECOMMENDATIONS = 10;

    private final QuestionRepository questions;
    private final ProfessionRepository professions;
    private final AssessmentResultRepository results;
    private final UserRepository users;

    public AssessmentService(QuestionRepository questions, ProfessionRepository professions,
                             AssessmentResultRepository results, UserRepository users) {
        this.questions = questions;
        this.professions = professions;
        this.results = results;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<QuestionDto> questions(String lang) {
        List<QuestionDto> out = new ArrayList<>();
        int number = 1;
        for (Question q : questions.findByActiveTrueOrderBySortOrderAsc()) {
            List<OptionDto> options = q.getOptions().stream()
                    .map(o -> new OptionDto(o.getId(), LangUtil.pick(lang, o.getLabelKk(), o.getLabelRu())))
                    .toList();
            out.add(new QuestionDto(q.getId(), number++, q.getCategory(), q.getType(), q.getMaxSelect(),
                    LangUtil.pick(lang, q.getTextKk(), q.getTextRu()), options));
        }
        return out;
    }

    @Transactional
    public ResultDto submit(Long userId, SubmitRequest request, String lang) {
        User user = users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found"));
        List<Question> active = questions.findByActiveTrueOrderBySortOrderAsc();
        List<QuestionDef> defs = active.stream().map(AssessmentService::toDef).toList();

        Map<Long, AnswerRequest> unique = new HashMap<>();
        for (AnswerRequest a : request.answers()) {
            unique.put(a.questionId(), a);
        }
        List<Answer> answers = unique.values().stream()
                .map(a -> new Answer(a.questionId(), a.optionIds(), a.rating())).toList();

        List<Long> missing = ScoringEngine.missingQuestionIds(defs, answers);
        if (!missing.isEmpty()) {
            throw ApiException.incompleteAssessment(missing);
        }
        Map<CareerDomain, DomainScore> scores;
        try {
            scores = ScoringEngine.score(defs, answers);
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest(e.getMessage());
        }

        List<Profession> active2 = professions.findByActiveTrue();
        Map<Long, Profession> byId = new HashMap<>();
        List<ProfessionProfile> profiles = new ArrayList<>();
        for (Profession p : active2) {
            byId.put(p.getId(), p);
            profiles.add(Mapper.profile(p));
        }
        List<Recommendation> ranked = RecommendationEngine.recommend(scores, profiles,
                user.getEducationLevel(), MAX_RECOMMENDATIONS);

        AssessmentResult result = new AssessmentResult(user);
        for (DomainScore s : scores.values()) {
            result.getScores().add(new ResultScore(s.domain().name(), BigDecimal.valueOf(s.raw()),
                    BigDecimal.valueOf(s.max()), BigDecimal.valueOf(s.percent())));
        }
        for (Recommendation r : ranked) {
            result.getRecommendations().add(new RecommendationRow(result, byId.get(r.professionId()), r.rank(),
                    BigDecimal.valueOf(r.compatibility()), BigDecimal.valueOf(r.domainFit()),
                    BigDecimal.valueOf(r.educationFit())));
        }
        results.save(result);
        return toDto(result, lang);
    }

    @Transactional(readOnly = true)
    public List<ResultSummary> history(Long userId, String lang) {
        return results.findByUserIdOrderByCreatedAtDesc(userId).stream().map(r -> summary(r, lang)).toList();
    }

    @Transactional(readOnly = true)
    public ResultDto result(Long userId, Long resultId, String lang) {
        AssessmentResult r = results.findByIdAndUserId(resultId, userId)
                .orElseThrow(() -> ApiException.notFound("Result not found"));
        return toDto(r, lang);
    }

    // ---- helpers (also used by DashboardService, inside its own transaction) ---------------------

    public ResultSummary summary(AssessmentResult r, String lang) {
        RecommendationRow top = r.getRecommendations().isEmpty() ? null : r.getRecommendations().get(0);
        return new ResultSummary(r.getId(), r.getCreatedAt(),
                top == null ? "" : LangUtil.pick(lang, top.getProfession().getNameKk(), top.getProfession().getNameRu()),
                top == null ? 0 : top.getCompatibility().doubleValue());
    }

    public ResultDto toDto(AssessmentResult r, String lang) {
        Map<CareerDomain, DomainScore> scoreMap = new EnumMap<>(CareerDomain.class);
        for (ResultScore s : r.getScores()) {
            CareerDomain d = Mapper.domain(s.getDomainCode());
            if (d != null) {
                scoreMap.put(d, new DomainScore(d, s.getRawPoints().doubleValue(),
                        s.getMaxPoints().doubleValue(), s.getPercent().doubleValue()));
            }
        }
        List<DomainScoreDto> scoreDtos = scoreMap.values().stream()
                .sorted(Comparator.comparingDouble(DomainScore::percent).reversed())
                .map(s -> new DomainScoreDto(s.domain().name(), s.domain().displayName(lang), s.percent()))
                .toList();

        List<RecommendationDto> recs = new ArrayList<>();
        for (RecommendationRow row : r.getRecommendations()) {
            Profession p = row.getProfession();
            List<Strength> strengths = RecommendationEngine.strengths(scoreMap, Mapper.profile(p));
            recs.add(new RecommendationDto(row.getRankNo(), row.getCompatibility().doubleValue(),
                    row.getDomainFit().doubleValue(), row.getEducationFit().doubleValue(),
                    Mapper.professionCard(p, lang),
                    ReasonText.reasons(strengths, row.getEducationFit().doubleValue(), LangUtil.normalize(lang)),
                    Mapper.splitList(LangUtil.pick(lang, p.getChallengesKk(), p.getChallengesRu())),
                    LangUtil.pick(lang, p.getLearningKk(), p.getLearningRu())));
        }
        return new ResultDto(r.getId(), r.getCreatedAt(), scoreDtos, recs);
    }

    private static QuestionDef toDef(Question q) {
        List<OptionDef> options = new ArrayList<>();
        for (AnswerOption o : q.getOptions()) {
            options.add(new OptionDef(o.getId(), toDomainMap(o.getPoints())));
        }
        return new QuestionDef(q.getId(), q.getType(), q.getMaxSelect(), options, toDomainMap(q.getRatingPoints()));
    }

    private static Map<CareerDomain, Integer> toDomainMap(Map<String, Integer> raw) {
        Map<CareerDomain, Integer> out = new EnumMap<>(CareerDomain.class);
        raw.forEach((code, points) -> {
            CareerDomain d = Mapper.domain(code);
            if (d != null) {
                out.put(d, points);
            }
        });
        return out;
    }
}

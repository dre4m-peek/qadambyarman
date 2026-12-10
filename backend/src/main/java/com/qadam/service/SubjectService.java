package com.qadam.service;

import com.qadam.dto.AssessmentDtos.DomainScoreDto;
import com.qadam.dto.AssessmentDtos.RecommendationDto;
import com.qadam.dto.SubjectDtos.SubjectDto;
import com.qadam.dto.SubjectDtos.SubjectMatchResult;
import com.qadam.engine.CareerDomain;
import com.qadam.engine.EntSubject;
import com.qadam.engine.Model.DomainScore;
import com.qadam.engine.Model.ProfessionProfile;
import com.qadam.engine.Model.Recommendation;
import com.qadam.engine.RecommendationEngine;
import com.qadam.engine.SubjectMatcher;
import com.qadam.entity.Profession;
import com.qadam.exception.ApiException;
import com.qadam.repository.ProfessionRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Public: professions that fit the chosen ЕНТ subjects. Uses the same formula as the career test. */
@Service
@Transactional(readOnly = true)
public class SubjectService {

    static final int MAX_RESULTS = 10;

    private final ProfessionRepository professions;

    public SubjectService(ProfessionRepository professions) {
        this.professions = professions;
    }

    public List<SubjectDto> subjects(String lang) {
        return Arrays.stream(EntSubject.values())
                .map(s -> new SubjectDto(s.name(), s.displayName(lang)))
                .toList();
    }

    public SubjectMatchResult match(List<String> codes, String lang) {
        String l = LangUtil.normalize(lang);
        List<EntSubject> chosen = new ArrayList<>();
        for (String code : codes) {
            EntSubject s = EntSubject.fromCode(code);
            if (s == null) {
                throw ApiException.badRequest("Unknown subject: " + code);
            }
            chosen.add(s);
        }
        Map<CareerDomain, DomainScore> scores;
        try {
            scores = SubjectMatcher.scores(chosen);
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest(e.getMessage());
        }

        Map<Long, Profession> byId = new HashMap<>();
        List<ProfessionProfile> profiles = new ArrayList<>();
        for (Profession p : professions.findByActiveTrue()) {
            byId.put(p.getId(), p);
            profiles.add(Mapper.profile(p));
        }
        List<Recommendation> ranked = SubjectMatcher.recommend(chosen, profiles, MAX_RESULTS);

        List<DomainScoreDto> scoreDtos = scores.values().stream()
                .sorted(Comparator.comparingDouble(DomainScore::percent).reversed())
                .map(s -> new DomainScoreDto(s.domain().name(), s.domain().displayName(lang), s.percent()))
                .toList();
        List<RecommendationDto> recs = new ArrayList<>();
        for (Recommendation r : ranked) {
            Profession p = byId.get(r.professionId());
            recs.add(new RecommendationDto(r.rank(), r.compatibility(), r.domainFit(), r.educationFit(),
                    Mapper.professionCard(p, l),
                    SubjectMatcher.reasons(RecommendationEngine.strengths(scores, Mapper.profile(p)), l),
                    Mapper.splitList(LangUtil.pick(l, p.getChallengesKk(), p.getChallengesRu())),
                    LangUtil.pick(l, p.getLearningKk(), p.getLearningRu())));
        }
        return new SubjectMatchResult(scoreDtos, recs, true);
    }
}

package com.qadam.service;

import com.qadam.dto.ClassroomDtos.ClassSummaryDto;
import com.qadam.dto.ClassroomDtos.ClassroomDto;
import com.qadam.dto.ClassroomDtos.DomainAverage;
import com.qadam.dto.ClassroomDtos.JoinedClassDto;
import com.qadam.dto.ClassroomDtos.TopProfession;
import com.qadam.engine.CareerDomain;
import com.qadam.engine.ClassSummaryEngine;
import com.qadam.engine.ClassSummaryEngine.MemberResult;
import com.qadam.engine.ClassSummaryEngine.ProfessionCount;
import com.qadam.engine.ClassSummaryEngine.Summary;
import com.qadam.entity.AssessmentResult;
import com.qadam.entity.Classroom;
import com.qadam.entity.Profession;
import com.qadam.entity.RecommendationRow;
import com.qadam.entity.ResultScore;
import com.qadam.entity.User;
import com.qadam.exception.ApiException;
import com.qadam.repository.AssessmentResultRepository;
import com.qadam.repository.ClassroomRepository;
import com.qadam.repository.ProfessionRepository;
import com.qadam.repository.UserRepository;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Classes for teachers. The numbers come from the pure-Java ClassSummaryEngine; this class only loads data. */
@Service
public class ClassroomService {

    /** No 0/O and 1/I/L: a code read from the blackboard cannot be mistaken. */
    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 6;
    private static final int TOP_PROFESSIONS = 5;
    private static final int MAX_CLASSES_PER_TEACHER = 20;
    private static final int MAX_STUDENTS_PER_CLASS = 100;

    private final SecureRandom random = new SecureRandom();
    private final ClassroomRepository classes;
    private final UserRepository users;
    private final AssessmentResultRepository results;
    private final ProfessionRepository professions;

    public ClassroomService(ClassroomRepository classes, UserRepository users,
                            AssessmentResultRepository results, ProfessionRepository professions) {
        this.classes = classes;
        this.users = users;
        this.results = results;
        this.professions = professions;
    }

    // ------------------------------------------------------------------------------- teacher

    @Transactional(readOnly = true)
    public List<ClassroomDto> myClasses(Long teacherId) {
        return classes.findByTeacherIdOrderByCreatedAtDesc(teacherId).stream().map(ClassroomService::dto).toList();
    }

    @Transactional
    public ClassroomDto create(Long teacherId, String name) {
        if (classes.findByTeacherIdOrderByCreatedAtDesc(teacherId).size() >= MAX_CLASSES_PER_TEACHER) {
            throw ApiException.conflict("TOO_MANY_CLASSES", "Too many classes");
        }
        User teacher = users.findById(teacherId).orElseThrow(() -> ApiException.notFound("User not found"));
        Classroom c = classes.save(new Classroom(teacher, name.trim(), newCode()));
        return dto(c);
    }

    @Transactional
    public void delete(Long teacherId, Long classId) {
        Classroom c = classes.findByIdAndTeacherId(classId, teacherId)
                .orElseThrow(() -> ApiException.notFound("Class not found"));
        classes.delete(c);
    }

    @Transactional(readOnly = true)
    public ClassSummaryDto summary(Long teacherId, Long classId, String lang) {
        Classroom c = classes.findByIdAndTeacherId(classId, teacherId)
                .orElseThrow(() -> ApiException.notFound("Class not found"));
        List<MemberResult> done = new ArrayList<>();
        for (User member : c.getMembers()) {
            List<AssessmentResult> all = results.findByUserIdOrderByCreatedAtDesc(member.getId());
            if (!all.isEmpty()) {
                done.add(memberResult(all.get(0)));
            }
        }
        Summary s = ClassSummaryEngine.summarize(c.getMembers().size(), done, TOP_PROFESSIONS);

        List<DomainAverage> domains = s.averageByDomain().entrySet().stream()
                .sorted(Map.Entry.<CareerDomain, Double>comparingByValue().reversed())
                .map(e -> new DomainAverage(e.getKey().name(), e.getKey().displayName(lang), e.getValue()))
                .toList();
        Map<Long, Profession> byId = professions.findAllById(
                s.topProfessions().stream().map(ProfessionCount::professionId).toList())
                .stream().collect(Collectors.toMap(Profession::getId, p -> p));
        List<TopProfession> top = s.topProfessions().stream()
                .filter(t -> byId.containsKey(t.professionId()))
                .map(t -> {
                    Profession p = byId.get(t.professionId());
                    return new TopProfession(p.getId(), p.getSlug(),
                            LangUtil.pick(lang, p.getNameKk(), p.getNameRu()), t.students());
                }).toList();
        return new ClassSummaryDto(dto(c), s.completed(), ClassSummaryEngine.MIN_GROUP, s.visible(), domains, top);
    }

    // ------------------------------------------------------------------------------- student

    @Transactional
    public JoinedClassDto join(Long userId, String rawCode) {
        String code = rawCode.trim().toUpperCase(Locale.ROOT);
        Classroom c = classes.findByJoinCode(code)
                .orElseThrow(() -> ApiException.notFound("No class with this code"));
        User user = users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found"));
        if (c.getMembers().size() >= MAX_STUDENTS_PER_CLASS && !c.getMembers().contains(user)) {
            throw ApiException.conflict("CLASS_FULL", "This class is full");
        }
        c.getMembers().add(user);   // a Set: joining twice changes nothing
        return joined(c);
    }

    @Transactional(readOnly = true)
    public List<JoinedClassDto> joinedClasses(Long userId) {
        return classes.findByMembersIdOrderByCreatedAtDesc(userId).stream().map(ClassroomService::joined).toList();
    }

    @Transactional
    public void leave(Long userId, Long classId) {
        Classroom c = classes.findById(classId).orElseThrow(() -> ApiException.notFound("Class not found"));
        c.getMembers().removeIf(m -> m.getId().equals(userId));
    }

    // ------------------------------------------------------------------------------- helpers

    private static MemberResult memberResult(AssessmentResult r) {
        Map<CareerDomain, Double> percents = new EnumMap<>(CareerDomain.class);
        for (ResultScore sc : r.getScores()) {
            CareerDomain d = Mapper.domain(sc.getDomainCode());
            if (d != null) {
                percents.put(d, sc.getPercent().doubleValue());
            }
        }
        List<Long> top = r.getRecommendations().stream()
                .limit(5).map(RecommendationRow::getProfession).map(Profession::getId).toList();
        return new MemberResult(percents, top);
    }

    private String newCode() {
        for (int attempt = 0; attempt < 20; attempt++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
            }
            if (!classes.existsByJoinCode(sb.toString())) {
                return sb.toString();
            }
        }
        throw ApiException.conflict("CODE_GENERATION_FAILED", "Could not create a class code, try again");
    }

    private static ClassroomDto dto(Classroom c) {
        return new ClassroomDto(c.getId(), c.getName(), c.getJoinCode(), c.getMembers().size(), c.getCreatedAt());
    }

    private static JoinedClassDto joined(Classroom c) {
        User t = c.getTeacher();
        return new JoinedClassDto(c.getId(), c.getName(), t.getFirstName() + " " + t.getLastName());
    }
}

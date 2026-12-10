package com.qadam.service;

import com.qadam.dto.AssessmentDtos.ResultDto;
import com.qadam.dto.AssessmentDtos.ResultSummary;
import com.qadam.dto.OtherDtos.ActivityItem;
import com.qadam.dto.OtherDtos.DashboardDto;
import com.qadam.entity.AssessmentResult;
import com.qadam.entity.Favorite;
import com.qadam.entity.FavoriteType;
import com.qadam.entity.User;
import com.qadam.exception.ApiException;
import com.qadam.repository.AssessmentResultRepository;
import com.qadam.repository.FavoriteRepository;
import com.qadam.repository.UserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Everything shown on the personal dashboard comes from the database rows of this user. */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final UserRepository users;
    private final AssessmentResultRepository results;
    private final FavoriteRepository favorites;
    private final AssessmentService assessments;

    public DashboardService(UserRepository users, AssessmentResultRepository results,
                            FavoriteRepository favorites, AssessmentService assessments) {
        this.users = users;
        this.results = results;
        this.favorites = favorites;
        this.assessments = assessments;
    }

    public DashboardDto dashboard(Long userId, String lang) {
        User user = users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found"));
        List<AssessmentResult> all = results.findByUserIdOrderByCreatedAtDesc(userId);
        List<Favorite> favs = favorites.findByUserIdOrderByCreatedAtDesc(userId);

        ResultDto latest = all.isEmpty() ? null : assessments.toDto(all.get(0), lang);
        List<ResultSummary> history = all.stream().limit(10).map(r -> assessments.summary(r, lang)).toList();

        List<ActivityItem> activity = new ArrayList<>();
        for (AssessmentResult r : all) {
            activity.add(new ActivityItem("TEST", r.getCreatedAt(), assessments.summary(r, lang).topProfession()));
        }
        for (Favorite f : favs) {
            String label = f.getType() == FavoriteType.PROFESSION
                    ? LangUtil.pick(lang, f.getProfession().getNameKk(), f.getProfession().getNameRu())
                    : LangUtil.pick(lang, f.getUniversity().getNameKk(), f.getUniversity().getNameRu());
            activity.add(new ActivityItem("FAVORITE_" + f.getType().name(), f.getCreatedAt(), label));
        }
        activity.sort(Comparator.comparing(ActivityItem::date).reversed());

        return new DashboardDto(user.getFirstName(), profileCompletion(user, !all.isEmpty()), all.size(),
                favs.stream().filter(f -> f.getType() == FavoriteType.PROFESSION).count(),
                favs.stream().filter(f -> f.getType() == FavoriteType.UNIVERSITY).count(),
                latest, history, activity.stream().limit(8).toList());
    }

    /** 7 checkpoints; each filled one is worth the same share. */
    static int profileCompletion(User u, boolean testTaken) {
        int done = 0;
        done += u.getFirstName() != null && !u.getFirstName().isBlank() ? 1 : 0;
        done += u.getLastName() != null && !u.getLastName().isBlank() ? 1 : 0;
        done += u.getEmail() != null ? 1 : 0;
        done += u.getEducationLevel() != null ? 1 : 0;
        done += u.getAge() != null ? 1 : 0;
        done += u.getCity() != null && !u.getCity().isBlank() ? 1 : 0;
        done += testTaken ? 1 : 0;
        return Math.round(done * 100f / 7);
    }
}

package com.qadam.entity;

import com.qadam.engine.Model.QuestionType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.hibernate.annotations.BatchSize;

/** One question of the career test. */
@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(nullable = false, length = 30)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QuestionType type;

    @Column(name = "max_select", nullable = false)
    private int maxSelect = 1;

    @Column(name = "text_kk", nullable = false, length = 500) private String textKk;
    @Column(name = "text_ru", nullable = false, length = 500) private String textRu;
    @Column(nullable = false) private boolean active = true;

    @OneToMany(mappedBy = "question", fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    @BatchSize(size = 50)
    private List<AnswerOption> options = new ArrayList<>();

    /** Only for RATING questions: points a rating of 5 gives to each domain (table question_scores). */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_scores", joinColumns = @JoinColumn(name = "question_id"))
    @MapKeyColumn(name = "domain_code")
    @Column(name = "points", nullable = false)
    @BatchSize(size = 50)
    private Map<String, Integer> ratingPoints = new HashMap<>();

    protected Question() {
    }

    public Long getId() { return id; }
    public int getSortOrder() { return sortOrder; }
    public String getCategory() { return category; }
    public QuestionType getType() { return type; }
    public int getMaxSelect() { return maxSelect; }
    public String getTextKk() { return textKk; }
    public String getTextRu() { return textRu; }
    public boolean isActive() { return active; }
    public List<AnswerOption> getOptions() { return options; }
    public Map<String, Integer> getRatingPoints() { return ratingPoints; }
}

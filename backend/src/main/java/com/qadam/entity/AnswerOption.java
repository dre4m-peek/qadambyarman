package com.qadam.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import java.util.HashMap;
import java.util.Map;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "answer_options")
public class AnswerOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id")
    private Question question;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "label_kk", nullable = false, length = 300) private String labelKk;
    @Column(name = "label_ru", nullable = false, length = 300) private String labelRu;

    /** domain code -> points this option gives (table option_scores). Never sent to the browser. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "option_scores", joinColumns = @JoinColumn(name = "option_id"))
    @MapKeyColumn(name = "domain_code")
    @Column(name = "points", nullable = false)
    @BatchSize(size = 100)
    private Map<String, Integer> points = new HashMap<>();

    protected AnswerOption() {
    }

    public Long getId() { return id; }
    public int getSortOrder() { return sortOrder; }
    public String getLabelKk() { return labelKk; }
    public String getLabelRu() { return labelRu; }
    public Map<String, Integer> getPoints() { return points; }
}

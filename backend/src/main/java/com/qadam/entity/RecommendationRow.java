package com.qadam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** One ranked profession inside a test result (table "recommendations"). */
@Entity
@Table(name = "recommendations")
public class RecommendationRow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "result_id")
    private AssessmentResult result;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profession_id")
    private Profession profession;

    @Column(name = "rank_no", nullable = false)
    private int rankNo;

    @Column(nullable = false)
    private BigDecimal compatibility;

    @Column(name = "domain_fit", nullable = false)
    private BigDecimal domainFit;

    @Column(name = "education_fit", nullable = false)
    private BigDecimal educationFit;

    protected RecommendationRow() {
    }

    public RecommendationRow(AssessmentResult result, Profession profession, int rankNo,
                             BigDecimal compatibility, BigDecimal domainFit, BigDecimal educationFit) {
        this.result = result;
        this.profession = profession;
        this.rankNo = rankNo;
        this.compatibility = compatibility;
        this.domainFit = domainFit;
        this.educationFit = educationFit;
    }

    public Long getId() { return id; }
    public AssessmentResult getResult() { return result; }
    public Profession getProfession() { return profession; }
    public int getRankNo() { return rankNo; }
    public BigDecimal getCompatibility() { return compatibility; }
    public BigDecimal getDomainFit() { return domainFit; }
    public BigDecimal getEducationFit() { return educationFit; }
}

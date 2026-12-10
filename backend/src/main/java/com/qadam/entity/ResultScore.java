package com.qadam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

/** One row of table result_scores: the score of one domain inside one test result. */
@Embeddable
public class ResultScore {

    @Column(name = "domain_code", nullable = false, length = 30)
    private String domainCode;

    @Column(name = "raw_points", nullable = false)
    private BigDecimal rawPoints;

    @Column(name = "max_points", nullable = false)
    private BigDecimal maxPoints;

    @Column(nullable = false)
    private BigDecimal percent;

    protected ResultScore() {
    }

    public ResultScore(String domainCode, BigDecimal rawPoints, BigDecimal maxPoints, BigDecimal percent) {
        this.domainCode = domainCode;
        this.rawPoints = rawPoints;
        this.maxPoints = maxPoints;
        this.percent = percent;
    }

    public String getDomainCode() { return domainCode; }
    public BigDecimal getRawPoints() { return rawPoints; }
    public BigDecimal getMaxPoints() { return maxPoints; }
    public BigDecimal getPercent() { return percent; }
}

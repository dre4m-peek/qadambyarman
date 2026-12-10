package com.qadam.entity;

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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import org.hibernate.annotations.BatchSize;

/** One profession of the catalog. Text exists in Kazakh (…Kk) and Russian (…Ru). */
@Entity
@Table(name = "professions")
public class Profession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private ProfessionCategory category;

    @Column(name = "name_kk", nullable = false, length = 150) private String nameKk;
    @Column(name = "name_ru", nullable = false, length = 150) private String nameRu;
    @Column(name = "short_kk", nullable = false, length = 300) private String shortKk;
    @Column(name = "short_ru", nullable = false, length = 300) private String shortRu;
    @Column(name = "description_kk", nullable = false, columnDefinition = "TEXT") private String descriptionKk;
    @Column(name = "description_ru", nullable = false, columnDefinition = "TEXT") private String descriptionRu;
    @Column(name = "skills_kk", nullable = false, length = 500) private String skillsKk;
    @Column(name = "skills_ru", nullable = false, length = 500) private String skillsRu;
    @Column(name = "challenges_kk", nullable = false, length = 500) private String challengesKk;
    @Column(name = "challenges_ru", nullable = false, length = 500) private String challengesRu;
    @Column(name = "learning_kk", nullable = false, length = 500) private String learningKk;
    @Column(name = "learning_ru", nullable = false, length = 500) private String learningRu;

    @Column(name = "salary_min") private Integer salaryMin;
    @Column(name = "salary_max") private Integer salaryMax;

    @Enumerated(EnumType.STRING)
    @Column(name = "demand_level", nullable = false, length = 12)
    private DemandLevel demandLevel;

    @Column(name = "entry_education_rank", nullable = false)
    private int entryEducationRank;

    @Column(nullable = false) private boolean popular;
    @Column(nullable = false) private boolean active = true;
    @Column(name = "data_is_sample", nullable = false) private boolean dataIsSample = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now(ZoneOffset.UTC);

    /** domain code (TECHNOLOGY ...) -> weight 0.10 .. 1.00, stored in table profession_domains. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profession_domains", joinColumns = @JoinColumn(name = "profession_id"))
    @MapKeyColumn(name = "domain_code")
    @Column(name = "weight", nullable = false)
    @BatchSize(size = 50)
    private Map<String, BigDecimal> domains = new HashMap<>();

    protected Profession() {
    }

    public Profession(String slug) {
        this.slug = slug;
    }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public ProfessionCategory getCategory() { return category; }
    public void setCategory(ProfessionCategory category) { this.category = category; }
    public String getNameKk() { return nameKk; }
    public void setNameKk(String v) { this.nameKk = v; }
    public String getNameRu() { return nameRu; }
    public void setNameRu(String v) { this.nameRu = v; }
    public String getShortKk() { return shortKk; }
    public void setShortKk(String v) { this.shortKk = v; }
    public String getShortRu() { return shortRu; }
    public void setShortRu(String v) { this.shortRu = v; }
    public String getDescriptionKk() { return descriptionKk; }
    public void setDescriptionKk(String v) { this.descriptionKk = v; }
    public String getDescriptionRu() { return descriptionRu; }
    public void setDescriptionRu(String v) { this.descriptionRu = v; }
    public String getSkillsKk() { return skillsKk; }
    public void setSkillsKk(String v) { this.skillsKk = v; }
    public String getSkillsRu() { return skillsRu; }
    public void setSkillsRu(String v) { this.skillsRu = v; }
    public String getChallengesKk() { return challengesKk; }
    public void setChallengesKk(String v) { this.challengesKk = v; }
    public String getChallengesRu() { return challengesRu; }
    public void setChallengesRu(String v) { this.challengesRu = v; }
    public String getLearningKk() { return learningKk; }
    public void setLearningKk(String v) { this.learningKk = v; }
    public String getLearningRu() { return learningRu; }
    public void setLearningRu(String v) { this.learningRu = v; }
    public Integer getSalaryMin() { return salaryMin; }
    public void setSalaryMin(Integer v) { this.salaryMin = v; }
    public Integer getSalaryMax() { return salaryMax; }
    public void setSalaryMax(Integer v) { this.salaryMax = v; }
    public DemandLevel getDemandLevel() { return demandLevel; }
    public void setDemandLevel(DemandLevel v) { this.demandLevel = v; }
    public int getEntryEducationRank() { return entryEducationRank; }
    public void setEntryEducationRank(int v) { this.entryEducationRank = v; }
    public boolean isPopular() { return popular; }
    public void setPopular(boolean v) { this.popular = v; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; }
    public boolean isDataIsSample() { return dataIsSample; }
    public void setDataIsSample(boolean v) { this.dataIsSample = v; }
    public Map<String, BigDecimal> getDomains() { return domains; }
}

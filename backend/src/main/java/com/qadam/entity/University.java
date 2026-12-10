package com.qadam.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "universities")
public class University {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80) private String slug;
    @Column(name = "name_kk", nullable = false, length = 200) private String nameKk;
    @Column(name = "name_ru", nullable = false, length = 200) private String nameRu;
    @Column(name = "city_code", nullable = false, length = 30) private String cityCode;
    @Column(name = "city_kk", nullable = false, length = 80) private String cityKk;
    @Column(name = "city_ru", nullable = false, length = 80) private String cityRu;
    @Column(name = "short_kk", nullable = false, length = 300) private String shortKk;
    @Column(name = "short_ru", nullable = false, length = 300) private String shortRu;
    @Column(nullable = false, length = 200) private String website;
    @Column(name = "admission_kk", nullable = false, length = 500) private String admissionKk;
    @Column(name = "admission_ru", nullable = false, length = 500) private String admissionRu;
    @Column(name = "data_is_sample", nullable = false) private boolean dataIsSample = true;
    // Added by migration V3 (all nullable: "no data" is a normal state, the site then says "check the university website").
    @Column(name = "gis_url", length = 300) private String gisUrl;
    @Column(name = "study_years_kk", length = 200) private String studyYearsKk;
    @Column(name = "study_years_ru", length = 200) private String studyYearsRu;
    @Column(name = "tuition_min") private Integer tuitionMin;
    @Column(name = "tuition_max") private Integer tuitionMax;
    @Column(name = "tuition_year") private Integer tuitionYear;
    @Column(name = "tuition_source", length = 300) private String tuitionSource;
    @Column(name = "tuition_note_kk", length = 300) private String tuitionNoteKk;
    @Column(name = "tuition_note_ru", length = 300) private String tuitionNoteRu;
    // Added by migration V5. institutionType: UNIVERSITY or COLLEGE. Booleans may be null = "no data".
    @Column(name = "institution_type", nullable = false, length = 20) private String institutionType = "UNIVERSITY";
    @Column(name = "has_dormitory") private Boolean hasDormitory;
    @Column(name = "dormitory_source", length = 300) private String dormitorySource;
    @Column(name = "has_military_department") private Boolean hasMilitaryDepartment;
    @Column(name = "military_source", length = 300) private String militarySource;
    @Column(nullable = false) private boolean active = true;

    @OneToMany(mappedBy = "university", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UniversityProgram> programs = new ArrayList<>();

    protected University() {
    }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getNameKk() { return nameKk; }
    public String getNameRu() { return nameRu; }
    public String getCityCode() { return cityCode; }
    public String getCityKk() { return cityKk; }
    public String getCityRu() { return cityRu; }
    public String getShortKk() { return shortKk; }
    public String getShortRu() { return shortRu; }
    public String getWebsite() { return website; }
    public String getAdmissionKk() { return admissionKk; }
    public String getAdmissionRu() { return admissionRu; }
    public boolean isDataIsSample() { return dataIsSample; }
    public String getGisUrl() { return gisUrl; }
    public String getStudyYearsKk() { return studyYearsKk; }
    public String getStudyYearsRu() { return studyYearsRu; }
    public Integer getTuitionMin() { return tuitionMin; }
    public Integer getTuitionMax() { return tuitionMax; }
    public Integer getTuitionYear() { return tuitionYear; }
    public String getTuitionSource() { return tuitionSource; }
    public String getTuitionNoteKk() { return tuitionNoteKk; }
    public String getTuitionNoteRu() { return tuitionNoteRu; }
    public String getInstitutionType() { return institutionType; }
    public Boolean getHasDormitory() { return hasDormitory; }
    public String getDormitorySource() { return dormitorySource; }
    public Boolean getHasMilitaryDepartment() { return hasMilitaryDepartment; }
    public String getMilitarySource() { return militarySource; }
    public boolean isActive() { return active; }
    public List<UniversityProgram> getPrograms() { return programs; }
}

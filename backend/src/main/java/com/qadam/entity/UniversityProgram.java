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

@Entity
@Table(name = "university_programs")
public class UniversityProgram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "university_id")
    private University university;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private ProfessionCategory category;

    @Column(name = "name_kk", nullable = false, length = 200) private String nameKk;
    @Column(name = "name_ru", nullable = false, length = 200) private String nameRu;

    protected UniversityProgram() {
    }

    public Long getId() { return id; }
    public University getUniversity() { return university; }
    public ProfessionCategory getCategory() { return category; }
    public String getNameKk() { return nameKk; }
    public String getNameRu() { return nameRu; }
}

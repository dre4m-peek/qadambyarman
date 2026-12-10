package com.qadam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "profession_categories")
public class ProfessionCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String code;

    @Column(name = "name_kk", nullable = false, length = 120)
    private String nameKk;

    @Column(name = "name_ru", nullable = false, length = 120)
    private String nameRu;

    protected ProfessionCategory() {
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getNameKk() { return nameKk; }
    public String getNameRu() { return nameRu; }
}

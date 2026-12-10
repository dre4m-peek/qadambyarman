package com.qadam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/** A saved profession or university of a user. Exactly one of profession / university is set. */
@Entity
@Table(name = "favorites")
public class Favorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FavoriteType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profession_id")
    private Profession profession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id")
    private University university;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now(ZoneOffset.UTC);

    protected Favorite() {
    }

    public static Favorite ofProfession(User user, Profession profession) {
        Favorite f = new Favorite();
        f.user = user;
        f.type = FavoriteType.PROFESSION;
        f.profession = profession;
        return f;
    }

    public static Favorite ofUniversity(User user, University university) {
        Favorite f = new Favorite();
        f.user = user;
        f.type = FavoriteType.UNIVERSITY;
        f.university = university;
        return f;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public FavoriteType getType() { return type; }
    public Profession getProfession() { return profession; }
    public University getUniversity() { return university; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

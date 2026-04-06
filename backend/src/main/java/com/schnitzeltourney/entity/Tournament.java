package com.schnitzeltourney.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "tournament")
@Getter
@Setter
@NoArgsConstructor
public class Tournament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "picture_path", length = 500)
    private String picturePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TournamentStatus status = TournamentStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "seeding_strategy", length = 20)
    private SeedingStrategy seedingStrategy = SeedingStrategy.RANDOM;

    @Enumerated(EnumType.STRING)
    @Column(name = "completion_mode", length = 20)
    private CompletionMode completionMode = CompletionMode.AUTO_COMPLETE;

    @Enumerated(EnumType.STRING)
    @Column(name = "format", length = 30)
    private TournamentFormat format = TournamentFormat.SINGLE_ELIMINATION;

    @Column(name = "bracket_reset_enabled")
    private Boolean bracketResetEnabled = false;

    @ManyToMany
    @JoinTable(
        name = "tournament_skill",
        joinColumns = @JoinColumn(name = "tournament_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private Set<Skill> skills = new HashSet<>();

    @OneToMany(mappedBy = "tournament", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TournamentParticipant> participants = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

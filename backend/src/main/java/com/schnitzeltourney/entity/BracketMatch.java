package com.schnitzeltourney.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "bracket_match")
@Getter
@Setter
@NoArgsConstructor
public class BracketMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    @ManyToOne
    @JoinColumn(name = "next_match_id")
    private BracketMatch nextMatch;

    @Column(name = "next_match_slot")
    private Integer nextMatchSlot;

    @ManyToOne
    @JoinColumn(name = "participant1_id")
    private TournamentParticipant participant1;

    @ManyToOne
    @JoinColumn(name = "participant2_id")
    private TournamentParticipant participant2;

    @ManyToOne
    @JoinColumn(name = "winner_id")
    private TournamentParticipant winner;

    @Column(name = "participant1_score")
    private Integer participant1Score;

    @Column(name = "participant2_score")
    private Integer participant2Score;

    @Column(name = "round_number", nullable = false)
    private Integer roundNumber;

    @Column(name = "match_position", nullable = false)
    private Integer matchPosition;

    @Column(name = "is_bye", nullable = false)
    private Boolean isBye = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "bracket_side", length = 20)
    private BracketSide bracketSide = BracketSide.MAIN;

    @ManyToOne
    @JoinColumn(name = "loser_next_match_id")
    private BracketMatch loserNextMatch;

    @Column(name = "loser_next_match_slot")
    private Integer loserNextMatchSlot;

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

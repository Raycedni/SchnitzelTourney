package com.schnitzeltourney.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tournament_skill_weight",
       uniqueConstraints = @UniqueConstraint(columnNames = {"tournament_id", "skill_id"}))
@Getter
@Setter
@NoArgsConstructor
public class TournamentSkillWeight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    @ManyToOne
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(nullable = false)
    private Integer weight;
}

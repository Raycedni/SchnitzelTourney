package com.schnitzeltourney.repository;

import com.schnitzeltourney.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, Long> {
}

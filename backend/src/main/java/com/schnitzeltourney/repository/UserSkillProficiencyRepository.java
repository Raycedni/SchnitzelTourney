package com.schnitzeltourney.repository;

import com.schnitzeltourney.entity.UserSkillProficiency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserSkillProficiencyRepository extends JpaRepository<UserSkillProficiency, Long> {
    List<UserSkillProficiency> findByUserId(Long userId);

    List<UserSkillProficiency> findBySkillId(Long skillId);

    Optional<UserSkillProficiency> findByUserIdAndSkillId(Long userId, Long skillId);

    List<UserSkillProficiency> findByUserIdInAndSkillIdIn(List<Long> userIds, List<Long> skillIds);
}

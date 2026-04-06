package com.schnitzeltourney.service;

import com.schnitzeltourney.dto.UserSkillProficiencyRequest;
import com.schnitzeltourney.dto.UserSkillProficiencyResponse;
import com.schnitzeltourney.entity.Skill;
import com.schnitzeltourney.entity.User;
import com.schnitzeltourney.entity.UserSkillProficiency;
import com.schnitzeltourney.mapper.UserSkillProficiencyMapper;
import com.schnitzeltourney.repository.SkillRepository;
import com.schnitzeltourney.repository.UserRepository;
import com.schnitzeltourney.repository.UserSkillProficiencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserSkillProficiencyService {

    private final UserSkillProficiencyRepository proficiencyRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillProficiencyMapper proficiencyMapper;

    public List<UserSkillProficiencyResponse> findByUserId(Long userId) {
        return proficiencyRepository.findByUserId(userId).stream()
                .map(this::toResponseWithKey)
                .toList();
    }

    public List<UserSkillProficiencyResponse> findBySkillId(Long skillId) {
        return proficiencyRepository.findBySkillId(skillId).stream()
                .map(this::toResponseWithKeyAndUser)
                .toList();
    }

    public UserSkillProficiencyResponse assignBySkill(Long skillId, Long userId, Integer rating) {
        UserSkillProficiencyRequest request = new UserSkillProficiencyRequest(skillId, rating);
        return assign(userId, request);
    }

    public void removeBySkill(Long skillId, Long userId) {
        remove(userId, skillId);
    }

    public UserSkillProficiencyResponse assign(Long userId, UserSkillProficiencyRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Skill skill = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found"));

        UserSkillProficiency proficiency = proficiencyRepository
                .findByUserIdAndSkillId(userId, request.getSkillId())
                .orElseGet(() -> {
                    UserSkillProficiency newProf = new UserSkillProficiency();
                    newProf.setUser(user);
                    newProf.setSkill(skill);
                    return newProf;
                });

        proficiency.setRating(request.getRating());
        proficiency = proficiencyRepository.save(proficiency);
        return toResponseWithKey(proficiency);
    }

    public void remove(Long userId, Long skillId) {
        UserSkillProficiency proficiency = proficiencyRepository.findByUserIdAndSkillId(userId, skillId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proficiency not found"));
        proficiencyRepository.delete(proficiency);
    }

    private UserSkillProficiencyResponse toResponseWithKey(UserSkillProficiency proficiency) {
        UserSkillProficiencyResponse response = proficiencyMapper.toResponse(proficiency);
        response.setSkillNameKey("skill." + proficiency.getSkill().getId() + ".name");
        return response;
    }

    private UserSkillProficiencyResponse toResponseWithKeyAndUser(UserSkillProficiency proficiency) {
        UserSkillProficiencyResponse response = toResponseWithKey(proficiency);
        response.setUserName(proficiency.getUser().getName());
        String picturePath = proficiency.getUser().getPicturePath();
        response.setUserPictureUrl(picturePath != null ? "/api/files/" + picturePath : null);
        return response;
    }
}

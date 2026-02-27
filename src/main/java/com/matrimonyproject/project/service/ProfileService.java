package com.matrimonyproject.project.service;

import com.matrimonyproject.project.dto.ProfileResponse;
import com.matrimonyproject.project.entity.Profile;
import com.matrimonyproject.project.repository.ProfileRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional(readOnly = true)
    public List<ProfileResponse> listAll() {
        return profileRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ProfileResponse toResponse(Profile profile) {
        ProfileResponse dto = new ProfileResponse();
        dto.setId(profile.getId());
        dto.setFullName(profile.getFullName());
        dto.setAge(profile.getAge());
        dto.setLocation(profile.getLocation());
        dto.setEducation(profile.getEducation());
        dto.setProfession(profile.getProfession());
        dto.setTag(profile.getTag());
        return dto;
    }
}

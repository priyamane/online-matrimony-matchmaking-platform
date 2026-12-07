package com.matrimonyproject.project.service;

import com.matrimonyproject.project.dto.ProfileResponse;
import com.matrimonyproject.project.dto.SearchResult;
import com.matrimonyproject.project.entity.Profile;
import com.matrimonyproject.project.repository.ProfileRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private static final double WEIGHT_RELIGION = 50;
    private static final double WEIGHT_LOCATION = 20;
    private static final double WEIGHT_EDUCATION = 15;
    private static final double WEIGHT_AGE = 15;

    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional(readOnly = true)
    public List<ProfileResponse> listFiltered(Integer ageFrom, Integer ageTo, String location, String religion, String education) {
        Specification<Profile> spec = buildSpec(ageFrom, ageTo, location, religion, education);
        return profileRepository.findAll(spec).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SearchResult search(Integer ageFrom, Integer ageTo, String location, String religion, String education, int page, int size) {
        Specification<Profile> spec = buildSpec(ageFrom, ageTo, location, religion, education);
        List<Profile> all = profileRepository.findAll(spec);

        List<ProfileResponse> scored = all.stream()
                .map(p -> toResponseWithScore(p, ageFrom, ageTo, location, religion, education))
                .sorted((a, b) -> Double.compare(b.getScore() == null ? 0 : b.getScore(), a.getScore() == null ? 0 : a.getScore()))
                .collect(Collectors.toList());

        int from = Math.max(page * size, 0);
        int to = Math.min(from + size, scored.size());
        List<ProfileResponse> pageContent = from >= to ? List.of() : scored.subList(from, to);

        SearchResult result = new SearchResult();
        result.setResults(pageContent);
        result.setTotal(scored.size());
        result.setPage(page);
        result.setSize(size);
        return result;
    }

    private Specification<Profile> buildSpec(Integer ageFrom, Integer ageTo, String location, String religion, String education) {
        Specification<Profile> spec = (root, query, cb) -> cb.conjunction();
        if (ageFrom != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("age"), ageFrom));
        }
        if (ageTo != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("age"), ageTo));
        }
        if (location != null && !location.isBlank()) {
            String like = "%" + location.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("location")), like));
        }
        if (religion != null && !religion.isBlank()) {
            String like = "%" + religion.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("religion")), like));
        }
        if (education != null && !education.isBlank()) {
            String like = "%" + education.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("education")), like));
        }
        return spec;
    }

    private ProfileResponse toResponseWithScore(Profile profile, Integer ageFrom, Integer ageTo, String location, String religion, String education) {
        ProfileResponse dto = toResponse(profile);
        double score = 0;
        if (religion != null && !religion.isBlank() && profile.getReligion() != null &&
                profile.getReligion().equalsIgnoreCase(religion.trim())) {
            score += WEIGHT_RELIGION;
        }
        if (location != null && !location.isBlank() && profile.getLocation() != null &&
                profile.getLocation().toLowerCase().contains(location.trim().toLowerCase())) {
            score += WEIGHT_LOCATION;
        }
        if (education != null && !education.isBlank() && profile.getEducation() != null &&
                profile.getEducation().toLowerCase().contains(education.trim().toLowerCase())) {
            score += WEIGHT_EDUCATION;
        }
        if (ageFrom != null && ageTo != null && profile.getAge() != null) {
            int mid = (ageFrom + ageTo) / 2;
            int diff = Math.abs(profile.getAge() - mid);
            score += Math.max(0, WEIGHT_AGE - diff); // closer to mid gets higher score
        } else if (ageFrom != null && profile.getAge() != null && profile.getAge() >= ageFrom) {
            score += WEIGHT_AGE * 0.5;
        } else if (ageTo != null && profile.getAge() != null && profile.getAge() <= ageTo) {
            score += WEIGHT_AGE * 0.5;
        }
        dto.setScore(score);
        return dto;
    }

    private ProfileResponse toResponse(Profile profile) {
        ProfileResponse dto = new ProfileResponse();
        dto.setId(profile.getId());
        dto.setFullName(profile.getFullName());
        dto.setAge(profile.getAge());
        dto.setLocation(profile.getLocation());
        dto.setEducation(profile.getEducation());
        dto.setReligion(profile.getReligion());
        dto.setProfession(profile.getProfession());
        dto.setImageUrl(profile.getImageUrl());
        return dto;
    }
}

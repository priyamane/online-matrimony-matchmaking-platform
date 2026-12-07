package com.matrimonyproject.project.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.matrimonyproject.project.entity.Profile;
import com.matrimonyproject.project.repository.ProfileRepository;
import com.matrimonyproject.project.service.ProfileService;
import com.matrimonyproject.project.dto.SearchResult;

@RestController
@RequestMapping("/profiles")
@CrossOrigin(origins = "*")
public class ProfileController {

    private final ProfileRepository repository;
    private final ProfileService profileService;

    public ProfileController(ProfileRepository repository) {
    public ProfileController(ProfileRepository repository, ProfileService profileService) {
        this.repository = repository;
        this.profileService = profileService;
    }

    @GetMapping
    public List<Profile> getAllProfiles() {
        return repository.findAll();
    }

    @GetMapping("/search")
    public SearchResult search(
            @RequestParam(required = false) Integer ageFrom,
            @RequestParam(required = false) Integer ageTo,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String religion,
            @RequestParam(required = false) String education,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return profileService.search(ageFrom, ageTo, location, religion, education, page, size);
    }

    @PostMapping
    public Profile createProfile(@RequestBody Profile profile) {
        return repository.save(profile);
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerProfile(
            @RequestParam("fullName") String fullName,
            @RequestParam("age") Integer age,
            @RequestParam("location") String location,
            @RequestParam("religion") String religion,
            @RequestParam("profession") String profession,
            @RequestParam("education") String education,
            @RequestParam("photo") MultipartFile photo) {

        try {
            // 1. Set up the upload directory (external folder for hosting compatibility)
            String uploadDir = "uploads/";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 2. Save the photo
            String fileName = System.currentTimeMillis() + "_" + photo.getOriginalFilename().replaceAll("\\s+", "_");
            Path filePath = uploadPath.resolve(fileName);
            Files.write(filePath, photo.getBytes());

            // 3. Save profile to PostgreSQL
            Profile newProfile = new Profile();
            newProfile.setFullName(fullName);
            newProfile.setAge(age);
            newProfile.setLocation(location);
            newProfile.setReligion(religion);
            newProfile.setProfession(profession);
            newProfile.setEducation(education);
            
            String fileUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/uploads/")
                    .path(fileName)
                    .toUriString();
            newProfile.setImageUrl(fileUrl);
            
            repository.save(newProfile);

            return ResponseEntity.ok("Success");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}
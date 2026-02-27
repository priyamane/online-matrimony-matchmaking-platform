package com.matrimonyproject.project.config;

import com.matrimonyproject.project.entity.Profile;
import com.matrimonyproject.project.repository.ProfileRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedProfiles(ProfileRepository profileRepository) {
        return args -> {
            if (profileRepository.count() > 0) {
                return;
            }

            List<Profile> seeds = List.of(
                    build("Ananya Rao", 28, "Bengaluru", "MBA, IIM", "Product Manager", "Matches 92%"),
                    build("Rahul Mehta", 30, "Pune", "B.Tech, IIT", "Senior Developer", "New"),
                    build("Fatima Khan", 27, "Hyderabad", "MS, Data Science", "Data Scientist", "Premium"),
                    build("Arjun Singh", 32, "Delhi", "LLB, DU", "Lawyer", "Verified")
            );

            profileRepository.saveAll(seeds);
        };
    }

    private Profile build(String name, int age, String location, String education, String profession, String tag) {
        Profile profile = new Profile();
        profile.setFullName(name);
        profile.setAge(age);
        profile.setLocation(location);
        profile.setEducation(education);
        profile.setProfession(profession);
        profile.setTag(tag);
        return profile;
    }
}

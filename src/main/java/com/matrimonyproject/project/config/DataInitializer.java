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
                    build("Ananya Rao", 28, "Bengaluru", "MBA, IIM", "Hindu", "Product Manager", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=300&q=80"),
                    build("Rahul Mehta", 30, "Pune", "B.Tech, IIT", "Hindu", "Senior Developer", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=80"),
                    build("Fatima Khan", 27, "Hyderabad", "MS, Data Science", "Muslim", "Data Scientist", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80"),
                    build("Arjun Singh", 32, "Delhi", "LLB, DU", "Sikh", "Lawyer", "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=300&q=80")
            );

            profileRepository.saveAll(seeds);
        };
    }

    private Profile build(String name, int age, String location, String education, String religion, String profession, String imageUrl) {
        Profile profile = new Profile();
        profile.setFullName(name);
        profile.setAge(age);
        profile.setLocation(location);
        profile.setEducation(education);
        profile.setReligion(religion);
        profile.setProfession(profession);
        profile.setImageUrl(imageUrl);
        return profile;
    }
}

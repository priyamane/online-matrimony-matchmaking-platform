package com.matrimonyproject.project.repository;

import com.matrimonyproject.project.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
}

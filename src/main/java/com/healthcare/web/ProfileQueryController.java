package com.healthcare.web;

import com.healthcare.domain.TrainerProfile;
import com.healthcare.domain.UserProfile;
import com.healthcare.repository.TrainerProfileRepository;
import com.healthcare.repository.UserProfileRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class ProfileQueryController {

    private final UserProfileRepository userRepo;
    private final TrainerProfileRepository trainerRepo;

    public ProfileQueryController(UserProfileRepository userRepo, TrainerProfileRepository trainerRepo) {
        this.userRepo = userRepo;
        this.trainerRepo = trainerRepo;
    }

    // 유저 프로필
    @GetMapping("/users")
    public ResponseEntity<List<UserProfile>> findAllUsers() {
        return ResponseEntity.ok(userRepo.findAll());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserProfile> findUser(@PathVariable Long id) {
        return userRepo.findById(id).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 트레이너 프로필
    @GetMapping("/trainers")
    public ResponseEntity<List<TrainerProfile>> findAllTrainers() {
        return ResponseEntity.ok(trainerRepo.findAll());
    }

    @GetMapping("/trainers/{id}")
    public ResponseEntity<TrainerProfile> findTrainer(@PathVariable Long id) {
        return trainerRepo.findById(id).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

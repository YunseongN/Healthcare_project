// src/main/java/com/healthcare/repository/MatchRepository.java
package com.healthcare.repository;

import com.healthcare.domain.Match;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {

    default Optional<Long> findUserProfileIdByMatchId(Long matchId) {
        return findById(matchId).map(Match::getUserProfileId);
    }

    default Optional<Long> findTrainerProfileIdByMatchId(Long matchId) {
        return findById(matchId).map(Match::getTrainerProfileId);
    }
}

package com.worldFeedBackend.repository;

import com.worldFeedBackend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    // Za leaderboard
    List<User> findTop10ByOrderByPointsDesc();
    List<User> findTop10ByOrderByStreakCountDesc();

    List<User> findByCity(String city);
    List<User> findByCountry(String country);

    @Query("SELECT u FROM User u WHERE u.totalVideos > 0 ORDER BY u.totalVideos DESC")
    List<User> findMostActiveUsers();
}
package com.designet.monitoring.users;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRole(Role role);
    Optional<User> findByPasswordSetupTokenHash(String passwordSetupTokenHash);

    // Placeholder: implement real project membership logic if needed.
    @Query("SELECT u FROM User u WHERE u.role = 'ADMIN'")
    List<User> findUsersByProjectId(String projectId);
}

package com.krikbuzz.repository;

import com.krikbuzz.entity.FanUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<FanUser, Long> {
    Optional<FanUser> findByEmail(String email);
    boolean existsByEmail(String email);
}

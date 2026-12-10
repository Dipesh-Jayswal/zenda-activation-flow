package com.zenda.activation.repository;

import com.zenda.activation.entity.Activation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivationRepository extends JpaRepository<Activation, Long> {

    Optional<Activation> findByStudentId(Long studentId);

    boolean existsByStudentId(Long studentId);
}

package com.zenda.activation.repository;

import com.zenda.activation.entity.FeeDetail;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeeDetailRepository extends JpaRepository<FeeDetail, Long> {

    Optional<FeeDetail> findByStudentId(Long studentId);
}

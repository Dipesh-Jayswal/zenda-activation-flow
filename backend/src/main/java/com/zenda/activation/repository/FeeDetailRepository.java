package com.zenda.activation.repository;

import com.zenda.activation.entity.FeeDetail;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeeDetailRepository extends JpaRepository<FeeDetail, Long> {

    Optional<FeeDetail> findByStudentId(Long studentId);

    Optional<FeeDetail> findFirstByStudentIdAndActiveTrue(Long studentId);

    Optional<FeeDetail> findFirstBySchoolIdAndActiveTrueOrderByIdAsc(Long schoolId);
}

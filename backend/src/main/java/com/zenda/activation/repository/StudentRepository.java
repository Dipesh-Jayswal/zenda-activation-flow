package com.zenda.activation.repository;

import com.zenda.activation.entity.Student;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @EntityGraph(attributePaths = {"school"})
    Optional<Student> findWithSchoolById(Long id);
}

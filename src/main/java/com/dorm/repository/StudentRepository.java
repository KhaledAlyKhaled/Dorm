package com.dorm.repository;

import com.dorm.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByUniversityId(String universityId);
    boolean existsByUniversityIdAndIdNot(String universityId, Long id);
    boolean existsByRoomId(Long roomId);
    long countByRoomId(Long roomId);
    List<Student> findAllByRoomId(Long roomId);
}

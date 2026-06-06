package com.session20_bai4.repository;

import com.session20_bai4.entity.Student;
import com.session20_bai4.entity.StudentToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentTokenRepository extends JpaRepository<StudentToken, Long> {
    Optional<StudentToken> findByTokenString(String tokenString);
    List<StudentToken> findByStudentAndIsRevokedFalse(Student student);
    List<StudentToken> findByStudentId(Long studentId);
}

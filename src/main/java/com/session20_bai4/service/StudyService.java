package com.session20_bai4.service;

import com.session20_bai4.client.CertificateClient;
import com.session20_bai4.dto.CertificateRequest;
import com.session20_bai4.dto.CertificateResponse;
import com.session20_bai4.dto.ClaimCertificateResponse;
import com.session20_bai4.dto.ProgressResponse;
import com.session20_bai4.entity.Course;
import com.session20_bai4.entity.Enrollment;
import com.session20_bai4.entity.Student;
import com.session20_bai4.exception.CourseNotCompletedException;
import com.session20_bai4.repository.CourseRepository;
import com.session20_bai4.repository.EnrollmentRepository;
import com.session20_bai4.repository.StudentRepository;
import com.session20_bai4.security.CustomStudentDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudyService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final CertificateClient certificateClient;

    public StudyService(EnrollmentRepository enrollmentRepository, StudentRepository studentRepository,
                        CourseRepository courseRepository, CertificateClient certificateClient) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.certificateClient = certificateClient;
    }

    private CustomStudentDetails getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomStudentDetails)) {
            throw new RuntimeException("Không tìm thấy thông tin đăng nhập trong Security Context");
        }
        return (CustomStudentDetails) authentication.getPrincipal();
    }

    @Transactional(readOnly = true)
    public ProgressResponse getMyProgress() {
        CustomStudentDetails userDetails = getCurrentUserDetails();
        Long studentId = userDetails.getId();

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);

        int totalLessonsCompleted = enrollments.stream()
                .mapToInt(Enrollment::getLessonsCompleted)
                .sum();

        List<String> graduatedCourses = enrollments.stream()
                .filter(e -> e.getLessonsCompleted() >= e.getCourse().getTotalLessons())
                .map(e -> e.getCourse().getTitle())
                .toList();

        return ProgressResponse.builder()
                .totalLessonsCompleted(totalLessonsCompleted)
                .graduatedCourses(graduatedCourses)
                .build();
    }

    @Transactional
    public ClaimCertificateResponse claimCertificate(Long courseId) {
        CustomStudentDetails userDetails = getCurrentUserDetails();
        Long studentId = userDetails.getId();

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));

        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("Sinh viên chưa đăng ký khóa học này"));

        if (enrollment.getLessonsCompleted() < course.getTotalLessons()) {
            throw new CourseNotCompletedException("Bạn chưa hoàn thành 100% khóa học \"" + course.getTitle() + "\" để nhận chứng chỉ.");
        }

        CertificateRequest feignRequest = CertificateRequest.builder()
                .studentName(student.getFullName())
                .courseTitle(course.getTitle())
                .build();

        CertificateResponse feignResponse = certificateClient.issueCertificate(feignRequest);

        return ClaimCertificateResponse.builder()
                .message("Nhận chứng chỉ thành công cho khóa học: " + course.getTitle())
                .certificateUrl(feignResponse.getCertificateUrl())
                .build();
    }
}

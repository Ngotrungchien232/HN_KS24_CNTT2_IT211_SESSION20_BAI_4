package com.session20_bai4.config;

import com.session20_bai4.entity.Course;
import com.session20_bai4.entity.Enrollment;
import com.session20_bai4.entity.Student;
import com.session20_bai4.repository.CourseRepository;
import com.session20_bai4.repository.EnrollmentRepository;
import com.session20_bai4.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(StudentRepository studentRepository, CourseRepository courseRepository,
                           EnrollmentRepository enrollmentRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (studentRepository.count() == 0) {
            // 1. Tạo sinh viên
            Student student1 = Student.builder()
                    .email("student1@gmail.com")
                    .password(passwordEncoder.encode("123456"))
                    .fullName("Nguyễn Văn A")
                    .isActive(true)
                    .build();

            Student student2 = Student.builder()
                    .email("student2@gmail.com")
                    .password(passwordEncoder.encode("123456"))
                    .fullName("Trần Thị B")
                    .isActive(true)
                    .build();

            studentRepository.save(student1);
            studentRepository.save(student2);

            // 2. Tạo khóa học
            Course course1 = Course.builder()
                    .title("Java Web Services")
                    .totalLessons(10)
                    .build();

            Course course2 = Course.builder()
                    .title("Spring Boot Microservices")
                    .totalLessons(12)
                    .build();

            Course course3 = Course.builder()
                    .title("ReactJS Developer")
                    .totalLessons(15)
                    .build();

            courseRepository.save(course1);
            courseRepository.save(course2);
            courseRepository.save(course3);

            // 3. Tạo đăng ký khóa học (Enrollments)
            // Sinh viên 1 hoàn thành khóa 1 (10/10) và khóa 3 (15/15), khóa 2 mới hoàn thành 6/12
            Enrollment e1 = Enrollment.builder()
                    .student(student1)
                    .course(course1)
                    .lessonsCompleted(10)
                    .enrolledDate(LocalDateTime.now().minusDays(5))
                    .build();

            Enrollment e2 = Enrollment.builder()
                    .student(student1)
                    .course(course2)
                    .lessonsCompleted(6)
                    .enrolledDate(LocalDateTime.now().minusDays(4))
                    .build();

            Enrollment e3 = Enrollment.builder()
                    .student(student1)
                    .course(course3)
                    .lessonsCompleted(15)
                    .enrolledDate(LocalDateTime.now().minusDays(3))
                    .build();

            // Sinh viên 2 mới hoàn thành khóa 1 được 5/10 bài
            Enrollment e4 = Enrollment.builder()
                    .student(student2)
                    .course(course1)
                    .lessonsCompleted(5)
                    .enrolledDate(LocalDateTime.now().minusDays(2))
                    .build();

            enrollmentRepository.save(e1);
            enrollmentRepository.save(e2);
            enrollmentRepository.save(e3);
            enrollmentRepository.save(e4);

            System.out.println("Đã khởi tạo dữ liệu mẫu thành công!");
        }
    }
}

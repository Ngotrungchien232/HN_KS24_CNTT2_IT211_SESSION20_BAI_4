package com.session20_bai4.service;

import com.session20_bai4.dto.LoginRequest;
import com.session20_bai4.dto.LoginResponse;
import com.session20_bai4.entity.Student;
import com.session20_bai4.entity.StudentToken;
import com.session20_bai4.repository.StudentRepository;
import com.session20_bai4.repository.StudentTokenRepository;
import com.session20_bai4.security.CustomStudentDetails;
import com.session20_bai4.security.JwtUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final StudentRepository studentRepository;
    private final StudentTokenRepository studentTokenRepository;

    public AuthService(AuthenticationManager authenticationManager, JwtUtils jwtUtils,
                       StudentRepository studentRepository, StudentTokenRepository studentTokenRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.studentRepository = studentRepository;
        this.studentTokenRepository = studentTokenRepository;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        CustomStudentDetails userDetails = (CustomStudentDetails) authentication.getPrincipal();

        Student student = studentRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));

        String refreshToken = jwtUtils.generateRefreshToken(student.getEmail());
        String accessToken = jwtUtils.generateAccessToken(student.getEmail(), refreshToken);

        StudentToken studentToken = StudentToken.builder()
                .tokenString(refreshToken)
                .isRevoked(false)
                .isExpired(false)
                .student(student)
                .build();
        studentTokenRepository.save(studentToken);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .email(student.getEmail())
                .fullName(student.getFullName())
                .build();
    }

    @Transactional(readOnly = true)
    public String refresh(String refreshToken) {
        if (refreshToken == null || !jwtUtils.validateToken(refreshToken)) {
            throw new RuntimeException("Refresh Token không hợp lệ hoặc đã hết hạn");
        }

        Optional<StudentToken> tokenOpt = studentTokenRepository.findByTokenString(refreshToken);
        if (tokenOpt.isEmpty() || tokenOpt.get().isRevoked() || tokenOpt.get().isExpired()) {
            throw new RuntimeException("Refresh Token đã bị thu hồi hoặc đăng xuất");
        }

        String email = jwtUtils.extractEmail(refreshToken);
        return jwtUtils.generateAccessToken(email, refreshToken);
    }

    @Transactional
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomStudentDetails)) {
            throw new RuntimeException("Không tìm thấy thông tin đăng nhập");
        }

        CustomStudentDetails userDetails = (CustomStudentDetails) authentication.getPrincipal();
        Student student = studentRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));

        List<StudentToken> activeTokens = studentTokenRepository.findByStudentAndIsRevokedFalse(student);
        
        activeTokens.stream()
                .forEach(token -> token.setRevoked(true));
                
        studentTokenRepository.saveAll(activeTokens);

        SecurityContextHolder.clearContext();
    }
}

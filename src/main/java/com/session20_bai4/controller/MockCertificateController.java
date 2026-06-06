package com.session20_bai4.controller;

import com.session20_bai4.dto.CertificateRequest;
import com.session20_bai4.dto.CertificateResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/mock-certificates")
public class MockCertificateController {

    @PostMapping
    public ResponseEntity<CertificateResponse> issueCertificate(@RequestBody CertificateRequest request) {
        String randomId = UUID.randomUUID().toString().substring(0, 8);
        CertificateResponse response = CertificateResponse.builder()
                .id(randomId)
                .studentName(request.getStudentName())
                .courseTitle(request.getCourseTitle())
                .certificateUrl("http://localhost:8080/certificates/download/" + randomId + ".pdf")
                .build();
        return ResponseEntity.ok(response);
    }
}

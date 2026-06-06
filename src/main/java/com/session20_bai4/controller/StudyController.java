package com.session20_bai4.controller;

import com.session20_bai4.dto.ClaimCertificateResponse;
import com.session20_bai4.dto.ProgressResponse;
import com.session20_bai4.service.StudyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/elearning/study")
public class StudyController {

    private final StudyService studyService;

    public StudyController(StudyService studyService) {
        this.studyService = studyService;
    }

    @GetMapping("/my-progress")
    public ResponseEntity<ProgressResponse> getMyProgress() {
        return ResponseEntity.ok(studyService.getMyProgress());
    }

    @PostMapping("/{courseId}/claim-certificate")
    public ResponseEntity<ClaimCertificateResponse> claimCertificate(@PathVariable Long courseId) {
        return ResponseEntity.ok(studyService.claimCertificate(courseId));
    }
}

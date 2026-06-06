package com.session20_bai4.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateRequest {
    private String studentName;
    private String courseTitle;
}

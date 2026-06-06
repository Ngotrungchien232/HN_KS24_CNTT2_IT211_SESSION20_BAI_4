package com.session20_bai4.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimCertificateResponse {
    private String message;
    private String certificateUrl;
}

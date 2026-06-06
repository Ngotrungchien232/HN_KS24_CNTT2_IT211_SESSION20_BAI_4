package com.session20_bai4.client;

import com.session20_bai4.dto.CertificateRequest;
import com.session20_bai4.dto.CertificateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "certificateClient", url = "${certificate.api.url}")
public interface CertificateClient {

    @PostMapping
    CertificateResponse issueCertificate(@RequestBody CertificateRequest request);
}

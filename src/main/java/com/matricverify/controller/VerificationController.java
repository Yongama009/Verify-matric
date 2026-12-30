package com.matricverify.controller;

import com.matricverify.dto.VerifyResponse;
import com.matricverify.service.CertificateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/verify")
public class VerificationController {

    private final CertificateService certificateService;

    public VerificationController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/certificate/{sha256}")
    public ResponseEntity<VerifyResponse> verifyCertificate(
            @PathVariable String sha256) {
        return ResponseEntity.ok(certificateService.verifyByHash(sha256));
    }
}
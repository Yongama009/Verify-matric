package com.matricverify.controller;

import com.matricverify.entity.Certificate;
import com.matricverify.entity.MatricRecord;
import com.matricverify.repository.MatricRecordRepository;
import com.matricverify.repository.UserRepository;
import com.matricverify.service.CertificateService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    private final CertificateService certificateService;
    private final MatricRecordRepository matricRecordRepository;
    private final UserRepository userRepository;

    public CertificateController(CertificateService certificateService,
                                 MatricRecordRepository matricRecordRepository,
                                 UserRepository userRepository) {
        this.certificateService = certificateService;
        this.matricRecordRepository = matricRecordRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(
            @RequestParam("matricRecordId") UUID matricRecordId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        Certificate certificate = certificateService.uploadCertificate(
                userId, matricRecordId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", certificate.getId(),
                "fileName", certificate.getFileName(),
                "mimeType", certificate.getMimeType(),
                "sha256", certificate.getSha256()));
    }

    @GetMapping("/{certificateId}/download")
    public ResponseEntity<Resource> download(
            @PathVariable UUID certificateId,
            Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        Certificate certificate = certificateService.downloadCertificate(
                certificateId, userId);
        String safeName = certificate.getFileName() == null
                ? "matric-certificate"
                : certificate.getFileName().replaceAll("[\\r\\n\"]", "_");
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(safeName, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(certificate.getMimeType()))
                .body(new ByteArrayResource(certificate.getFileData()));
    }

    @PostMapping("/matric-records")
    public ResponseEntity<Map<String, Object>> createMatricRecord(
            @RequestParam("examYear") Integer examYear,
            @RequestParam(value = "examType", required = false,
                    defaultValue = "NSC") String examType,
            Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User not found"));
        MatricRecord record = new MatricRecord();
        record.setUser(user);
        record.setExamYear(examYear);
        record.setExamType(examType);
        MatricRecord saved = matricRecordRepository.save(record);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", saved.getId(),
                "examYear", saved.getExamYear(),
                "examType", saved.getExamType()));
    }
}
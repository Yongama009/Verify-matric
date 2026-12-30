package com.matricverify.service;

import com.matricverify.dto.VerifyResponse;
import com.matricverify.entity.Certificate;
import com.matricverify.entity.MatricRecord;
import com.matricverify.entity.User;
import com.matricverify.repository.CertificateRepository;
import com.matricverify.repository.MatricRecordRepository;
import com.matricverify.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final MatricRecordRepository matricRecordRepository;
    private final UserRepository userRepository;
    private final CryptoService cryptoService;

    public CertificateService(CertificateRepository certificateRepository,
                              MatricRecordRepository matricRecordRepository,
                              UserRepository userRepository,
                              CryptoService cryptoService) {
        this.certificateRepository = certificateRepository;
        this.matricRecordRepository = matricRecordRepository;
        this.userRepository = userRepository;
        this.cryptoService = cryptoService;
    }

    @Transactional
    public Certificate uploadCertificate(UUID userId, UUID matricRecordId,
                                         MultipartFile file) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Certificate file is empty");
        }
        String contentType = file.getContentType();
        if (contentType == null
                || !(contentType.equals("application/pdf")
                || contentType.startsWith("image/"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only PDF or image certificates are allowed");
        }

        MatricRecord record = matricRecordRepository.findById(matricRecordId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Matric record not found"));
        if (!record.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Certificate does not belong to this user");
        }
        Optional<Certificate> existing = certificateRepository.findByMatricRecordId(matricRecordId);
        if (existing.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This matric record already has a certificate");
        }

        try {
            byte[] data = file.getBytes();
            if (data.length == 0 || data.length > 10 * 1024 * 1024) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Certificate must be between 1 byte and 10 MB");
            }
            Certificate certificate = new Certificate();
            certificate.setMatricRecord(record);
            certificate.setFileName(file.getOriginalFilename());
            certificate.setMimeType(contentType);
            certificate.setFileData(data);
            certificate.setSha256(cryptoService.sha256(data));
            return certificateRepository.save(certificate);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Could not read certificate file");
        }
    }

    @Transactional(readOnly = true)
    public Certificate downloadCertificate(UUID certificateId, UUID userId) {
        Certificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Certificate not found"));
        UUID ownerId = certificate.getMatricRecord().getUser().getId();
        if (!ownerId.equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You are not allowed to download this certificate");
        }
        return certificate;
    }

    @Transactional(readOnly = true)
    public VerifyResponse verifyByHash(String sha256) {
        Optional<Certificate> certificate = certificateRepository.findBySha256(
                sha256.trim().toLowerCase());
        if (certificate.isEmpty()) {
            return new VerifyResponse(false, null, sha256, null,
                    "No matching certificate was found");
        }
        Certificate found = certificate.get();
        return new VerifyResponse(true, found.getId(), found.getSha256(),
                found.getMatricRecord().getExamYear(),
                "Certificate verified");
    }
}
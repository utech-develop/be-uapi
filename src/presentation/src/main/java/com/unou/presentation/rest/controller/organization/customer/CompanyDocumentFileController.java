package com.unou.presentation.rest.controller.organization.customer;

import com.unou.application.port.in.CompanyDocumentFileUseCase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/companies/{companyId}/verification/documents")
public class CompanyDocumentFileController {
    private final CompanyDocumentFileUseCase files;
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public com.unou.application.dto.result.StoredFileResult upload(@PathVariable @Positive Long companyId,
            @RequestParam("file") MultipartFile file, HttpServletRequest request) throws IOException {
        return files.upload(companyId, file.getOriginalFilename(), file.getContentType(), file.getBytes(),
                (Long) request.getAttribute("authenticatedUserId"));
    }
    @GetMapping("/{fileId}")
    public ResponseEntity<byte[]> download(@PathVariable @Positive Long companyId, @PathVariable @Positive Long fileId) {
        return response(companyId, fileId);
    }

    private ResponseEntity<byte[]> response(Long companyId, Long fileId) {
        var file = files.download(companyId, fileId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.mimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .body(file.content());
    }
}

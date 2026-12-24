package com.unou.presentation.rest.controller.organization.customer;

import com.unou.application.port.in.TourImageFileUseCase;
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
public class CompanyMediaController {
    private final TourImageFileUseCase tourImages;

    @PostMapping(value="/api/v1/companies/{companyId}/tour-images", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public com.unou.application.dto.result.StoredFileResult uploadTourImage(@PathVariable @Positive Long companyId,
            @RequestParam("file") MultipartFile file, HttpServletRequest request) throws IOException {
        return tourImages.upload(companyId, file.getOriginalFilename(), file.getContentType(), file.getBytes(),
                (Long) request.getAttribute("authenticatedUserId"));
    }

    @GetMapping("/api/v1/companies/{companyId}/tour-images/{fileId}")
    public ResponseEntity<byte[]> getTourImage(@PathVariable @Positive Long companyId, @PathVariable @Positive Long fileId) {
        var file = tourImages.download(companyId, fileId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.mimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .body(file.content());
    }
}

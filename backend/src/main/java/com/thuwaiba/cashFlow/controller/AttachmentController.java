package com.thuwaiba.cashFlow.controller;

import com.thuwaiba.cashFlow.dto.AttachmentFilterRequest;
import com.thuwaiba.cashFlow.model.Attachment;
import com.thuwaiba.cashFlow.other.ApiResponse;
import com.thuwaiba.cashFlow.service.AttachmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/attachments")
@Validated
public class AttachmentController {

    @Autowired
    private AttachmentService attachmentService;

    @Value("${file.upload.directory:uploads/attachments}")
    private String uploadDir;

    // ==================== CHUNKED UPLOAD ====================

    @PostMapping("/upload-chunk")
    public ResponseEntity<ApiResponse> uploadChunk(
            @RequestParam("chunk") @NotNull(message = "Chunk file is required") MultipartFile chunk,
            @RequestParam("chunkIndex") @Min(value = 0, message = "chunkIndex must be >= 0") int chunkIndex,
            @RequestParam("totalChunks") @Min(value = 1, message = "totalChunks must be at least 1") int totalChunks,
            @RequestParam("fileIdentifier") @NotBlank(message = "fileIdentifier is required") String fileIdentifier,
            @RequestParam("originalFileName") @NotBlank(message = "originalFileName is required") String originalFileName,
            @RequestParam("mimeType") @NotBlank(message = "mimeType is required") String mimeType,
            @RequestParam("userId") @NotNull(message = "userId is required") Long userId) {

        ApiResponse response = attachmentService.uploadChunk(
                chunk, chunkIndex, totalChunks, fileIdentifier,
                originalFileName, mimeType, userId);

        // If it's the last chunk and the merge succeeded, return 200; otherwise, 400 or 500
        // But we'll rely on the ApiResponse's success flag.
        return statusResponse(response);
    }

    // ==================== FILE DOWNLOAD ====================

    @GetMapping("/download/{storedFileName}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String storedFileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(storedFileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            // Determine content type (optional)
            String contentType = "application/octet-stream";
            // You could guess from file extension or use the stored mime type (not available here)

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ==================== CRUD OPERATIONS ====================

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteAttachment(@PathVariable Long id) {
        ApiResponse response = attachmentService.deleteAttachment(id);
        return statusResponse(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getAttachmentById(@PathVariable Long id) {
        ApiResponse response = attachmentService.getAttachmentById(id);
        return statusResponse(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> getAttachmentsByUser(@PathVariable Long userId) {
        ApiResponse response = attachmentService.getAttachmentsByUser(userId);
        return ResponseEntity.ok(response); // always returns success or error inside ApiResponse
    }

    // ==================== FILTERED & PAGINATED LIST ====================

    @GetMapping
    public ResponseEntity<ApiResponse> getFilteredAttachments(
            @Valid @ModelAttribute AttachmentFilterRequest filter) {
        // Extract parameters from the DTO
        ApiResponse response = attachmentService.getFilteredAttachments(
                filter.getAttachmentId(),
                filter.getFileName(),
                filter.getUserId(),
                filter.getCreateAtStart(),
                filter.getCreateAtEnd(),
                filter.getPage(),
                filter.getSize(),
                filter.getSortBy(),
                filter.getSortDir()
        );
        return ResponseEntity.ok(response);
    }

    // ==================== HELPER ====================

    private ResponseEntity<ApiResponse> statusResponse(ApiResponse response) {
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            // You can refine status codes based on error messages (e.g., "not found" -> 404)
            if (response.getMessage() != null && response.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            return ResponseEntity.badRequest().body(response);
        }
    }
}
package com.thuwaiba.cashFlow.service;

import com.thuwaiba.cashFlow.model.Attachment;
import com.thuwaiba.cashFlow.model.Users;
import com.thuwaiba.cashFlow.other.ApiResponse;
import com.thuwaiba.cashFlow.other.TimeUtil;
import com.thuwaiba.cashFlow.repository.AttachmentRepository;
import com.thuwaiba.cashFlow.repository.UsersRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final UsersRepository usersRepository;

    @Value("${file.upload.directory:uploads/attachments}")
    private String uploadDir;

    @Value("${file.chunk.temp.directory:uploads/temp}")
    private String tempChunkDir;

    // ==================== CHUNKED UPLOAD METHODS ====================
    public ApiResponse uploadChunk(MultipartFile chunk,
                                   int chunkIndex,
                                   int totalChunks,
                                   String fileIdentifier,
                                   String originalFileName,
                                   String mimeType,
                                   Long userId) {
        try {
            // Create temp directory for this fileIdentifier
            Path chunkDir = Paths.get(tempChunkDir, fileIdentifier);
            Files.createDirectories(chunkDir);

            // Save the chunk
            String chunkFileName = String.format("chunk_%d", chunkIndex);
            Path chunkPath = chunkDir.resolve(chunkFileName);
            Files.write(chunkPath, chunk.getBytes());

            // Check if this is the last chunk
            if (chunkIndex == totalChunks - 1) {
                // Merge all chunks and create the final attachment
                return mergeChunksAndSave(fileIdentifier, totalChunks, originalFileName, mimeType, userId);
            }

            return new ApiResponse(true, "Chunk " + (chunkIndex + 1) + " of " + totalChunks + " uploaded");
        } catch (IOException e) {
            return new ApiResponse(false, "Failed to upload chunk: " + e.getMessage());
        }
    }

    private ApiResponse mergeChunksAndSave(String fileIdentifier,
                                           int totalChunks,
                                           String originalFileName,
                                           String mimeType,
                                           Long userId) {
        try {
            Path chunkDir = Paths.get(tempChunkDir, fileIdentifier);
            if (!Files.exists(chunkDir)) {
                return new ApiResponse(false, "Chunk directory not found");
            }

            // Generate final file name with UUID to avoid collisions
            String extension = "";
            int dotIndex = originalFileName.lastIndexOf(".");
            if (dotIndex > 0) {
                extension = originalFileName.substring(dotIndex);
            }
            String storedFileName = UUID.randomUUID().toString() + extension;
            Path finalFilePath = Paths.get(uploadDir, storedFileName);
            Files.createDirectories(finalFilePath.getParent());

            // Merge chunks in order
            try (OutputStream out = new FileOutputStream(finalFilePath.toFile())) {
                for (int i = 0; i < totalChunks; i++) {
                    Path chunkPath = chunkDir.resolve("chunk_" + i);
                    if (!Files.exists(chunkPath)) {
                        return new ApiResponse(false, "Missing chunk " + i);
                    }
                    Files.copy(chunkPath, out);
                    out.flush();
                }
            }

            // Calculate file size
            long fileSize = Files.size(finalFilePath);

            // Create Attachment entity
            Attachment attachment;
            Users users = usersRepository.findById(userId).orElse(null);
            if (users == null){
                Files.deleteIfExists(Paths.get(finalFilePath.toString()));
                deleteDirectory(chunkDir.toFile());
                return new ApiResponse(false, "User not found");
            }
            if (users.getAttachment() == null){
                attachment = new Attachment();
                attachment.setUsers(users);
                attachment.setCreateAt(TimeUtil.now());

            }
            else {
                attachment = users.getAttachment();
                attachment.setUpdateAt(TimeUtil.now());
                Files.deleteIfExists(Paths.get(attachment.getFilePath()));
            }

            attachment.setFileName(originalFileName);
            attachment.setFilePath(finalFilePath.toString());
            attachment.setMimeType(mimeType);
            attachment.setUrl("/attachments/download/" + storedFileName);
            attachment.setSize(fileSize);

            Attachment saved = attachmentRepository.save(attachment);

            // Clean up temp directory
            deleteDirectory(chunkDir.toFile());

            return new ApiResponse(true, "File uploaded successfully", saved, saved.getId());
        } catch (IOException e) {
            return new ApiResponse(false, "Failed to merge chunks: " + e.getMessage());
        }
    }

    private void deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteDirectory(child);
                }
            }
        }
        dir.delete();
    }

    // ==================== OTHER CRUD METHODS ====================

    public ApiResponse deleteAttachment(Long id) {
        try {
            Attachment attachment = attachmentRepository.findById(id).orElse(null);
            if (attachment == null) {
                return new ApiResponse(false, "Attachment not found");
            }
            // Delete physical file
            Files.deleteIfExists(Paths.get(attachment.getFilePath()));
            attachmentRepository.delete(attachment);
            return new ApiResponse(true, "Attachment deleted");
        } catch (IOException e) {
            return new ApiResponse(false, "Failed to delete file: " + e.getMessage());
        }
    }

    public ApiResponse getAttachmentById(Long id) {
        try {
            Attachment attachment = attachmentRepository.findById(id).orElse(null);
            if (attachment == null) {
                return new ApiResponse(false, "Attachment not found");
            }
            return new ApiResponse(true, "Attachment found", attachment);
        }
        catch (Exception e) {
            return new ApiResponse(false, "Failed to retrieve attachments: " + e.getMessage());
        }
    }

    public ApiResponse getAttachmentsByUser(Long userId) {
        try {
            List<Attachment> attachments = attachmentRepository.findAll((root, query, cb) ->
                    cb.equal(root.get("users").get("id"), userId));
            return new ApiResponse(true, "User attachments retrieved", attachments);
        }
        catch (Exception e) {
            return new ApiResponse(false, "Failed to retrieve attachments: " + e.getMessage());
        }
    }

    // ==================== FILTER WITH PAGINATION ====================

    public ApiResponse getFilteredAttachments(
            Long attachmentId,
            String fileName,
            Long userId,
            LocalDateTime createAtStart,
            LocalDateTime createAtEnd,
            int page, int size, String sortBy, String sortDir) {

        try {
            Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                    Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Specification<Attachment> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<>();

                if (attachmentId != null) {
                    predicates.add(cb.equal(root.get("id"), attachmentId));
                }
                if (fileName != null && !fileName.trim().isEmpty()) {
                    predicates.add(cb.like(cb.lower(root.get("fileName")), "%" + fileName.toLowerCase() + "%"));
                }
                if (userId != null) {
                    predicates.add(cb.equal(root.get("users").get("id"), userId));
                }
                if (createAtStart != null && createAtEnd != null) {
                    predicates.add(cb.between(root.get("createAt"), createAtStart, createAtEnd));
                } else if (createAtStart != null) {
                    predicates.add(cb.greaterThanOrEqualTo(root.get("createAt"), createAtStart));
                } else if (createAtEnd != null) {
                    predicates.add(cb.lessThanOrEqualTo(root.get("createAt"), createAtEnd));
                }

                return cb.and(predicates.toArray(new Predicate[0]));
            };

            Page<Attachment> attachmentPage = attachmentRepository.findAll(spec, pageable);
            return new ApiResponse(true, "Attachments retrieved", attachmentPage);
        } catch (Exception e) {
            return new ApiResponse(false, "Failed to retrieve attachments: " + e.getMessage());
        }
    }
}

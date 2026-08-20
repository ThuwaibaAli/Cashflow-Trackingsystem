package com.thuwaiba.cashFlow.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter
@Setter
public class AttachmentFilterRequest {

    private Long attachmentId;
    private String fileName;
    private Long userId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime createAtStart;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime createAtEnd;

    @Min(value = 0, message = "Page must be >= 0")
    private int page = 0;

    @Min(value = 1, message = "Size must be >= 1")
    private int size = 10;

    private String sortBy = "createAt";

    @Pattern(regexp = "asc|desc|ASC|DESC", message = "sortDir must be 'asc' or 'desc'")
    private String sortDir = "desc";

}
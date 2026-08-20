package com.thuwaiba.cashFlow.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Attachment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fileName;
    private String filePath;
    private String mimeType;
    private String url;
    private Long size;
    @JsonIgnore
    @OneToOne
    private Users users;
    private LocalDateTime createAt = LocalDateTime.now();
    private LocalDateTime updateAt;
}


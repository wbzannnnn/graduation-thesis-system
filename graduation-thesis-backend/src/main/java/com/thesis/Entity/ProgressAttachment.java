package com.thesis.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

/** 独立保存附件，进度列表只读取引用，不加载或返回文件内容。 */
@Entity
@Table(name = "progress_attachments")
public class ProgressAttachment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false, unique = true, length = 50)
    private String reference;
    @Column(nullable = false)
    private Integer studentId;
    @Column(nullable = false)
    private Integer projectId;
    @Column(nullable = false)
    private Integer stage;
    @Column(nullable = false)
    private LocalDateTime uploadedAt;
    private Integer recordId;
    @Column(nullable = false, length = 200)
    private String filename;
    @Lob @JsonIgnore @Column(nullable = false)
    private byte[] contents;

    protected ProgressAttachment() {}

    public ProgressAttachment(Integer studentId, Integer projectId, int stage, String filename, byte[] contents) {
        this.reference = "urn:uuid:" + UUID.randomUUID();
        this.studentId = studentId;
        this.projectId = projectId;
        this.stage = stage;
        this.filename = filename;
        this.contents = contents;
        this.uploadedAt = LocalDateTime.now();
    }

    public String getReference() { return reference; }
    public void bind(Integer recordId) { this.recordId = recordId; }
}

package com.thesis.Repository;

import com.thesis.Entity.ProgressAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ProgressAttachmentRepository extends JpaRepository<ProgressAttachment, Integer> {
    @Modifying
    @Query("delete from ProgressAttachment a where a.recordId is null " +
           "and (a.studentId = :student or a.uploadedAt < :cutoff)")
    void discardDrafts(@Param("student") Integer student, @Param("cutoff") LocalDateTime cutoff);

    @Query("select a from ProgressAttachment a where a.reference = :reference and a.studentId = :student " +
           "and a.projectId = :project and a.stage = :stage and a.recordId is null and a.uploadedAt >= :cutoff")
    Optional<ProgressAttachment> findDraft(@Param("reference") String reference, @Param("student") Integer student,
            @Param("project") Integer project, @Param("stage") int stage, @Param("cutoff") LocalDateTime cutoff);
}

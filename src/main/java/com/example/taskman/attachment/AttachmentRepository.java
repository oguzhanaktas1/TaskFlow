package com.example.taskman.attachment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    @Query("""
            SELECT a FROM Attachment a
            JOIN FETCH a.uploadedBy
            WHERE a.task.id = :taskId
            ORDER BY a.createdAt ASC
            """)
    List<Attachment> findByTaskIdWithUploader(@Param("taskId") Long taskId);

    /** AccessGuard için: task → board → workspace zincirini yükler. */
    @Query("""
            SELECT a FROM Attachment a
            JOIN FETCH a.task t
            JOIN FETCH t.board b
            JOIN FETCH b.workspace
            WHERE a.id = :id
            """)
    Optional<Attachment> findByIdWithTask(@Param("id") Long id);
}

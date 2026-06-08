package com.example.taskman.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    /** Kanban detail: board'daki tüm task'ları assignee'larla birlikte çeker. */
    @Query("""
            SELECT DISTINCT t FROM Task t
            LEFT JOIN FETCH t.assignees
            WHERE t.board.id = :boardId
            ORDER BY t.column.id ASC, t.position ASC
            """)
    List<Task> findByBoardIdWithAssignees(@Param("boardId") Long boardId);

    /** Task list endpoint: filtre + tam detay. */
    @Query("""
            SELECT DISTINCT t FROM Task t
            LEFT JOIN FETCH t.assignees
            LEFT JOIN FETCH t.createdBy
            WHERE t.board.id = :boardId
            ORDER BY t.column.id ASC, t.position ASC
            """)
    List<Task> findByBoardIdWithDetails(@Param("boardId") Long boardId);

    @Query("SELECT MAX(t.position) FROM Task t WHERE t.column.id = :columnId")
    Optional<Double> findMaxPositionByColumnId(@Param("columnId") Long columnId);

    @Query("""
            SELECT t FROM Task t
            JOIN FETCH t.board b
            JOIN FETCH b.workspace
            JOIN FETCH t.column c
            LEFT JOIN FETCH t.assignees
            LEFT JOIN FETCH t.createdBy
            WHERE t.id = :id
            """)
    Optional<Task> findByIdWithDetails(@Param("id") Long id);

    boolean existsByColumnId(Long columnId);

    /** Renormalizasyon için kolon içindeki task'ları sırayla çeker. */
    List<Task> findByColumnIdOrderByPosition(Long columnId);
}

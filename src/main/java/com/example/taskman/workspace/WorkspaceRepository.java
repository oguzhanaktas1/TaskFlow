package com.example.taskman.workspace;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkspaceRepository extends JpaRepository<Workspace, Long> {

    boolean existsBySlug(String slug);

    /** JOIN FETCH owner — üye olan workspace'leri N+1 olmadan çeker */
    @Query("""
            SELECT DISTINCT w FROM Workspace w
            JOIN FETCH w.owner
            WHERE EXISTS (
                SELECT wm FROM WorkspaceMember wm
                WHERE wm.workspace = w AND wm.user.id = :userId
            )
            """)
    List<Workspace> findAllByMemberUserId(@Param("userId") Long userId);
}

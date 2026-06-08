package com.example.taskman.workspace;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, Long> {

    Optional<WorkspaceMember> findByWorkspaceIdAndUserId(Long workspaceId, Long userId);

    boolean existsByWorkspaceIdAndUserId(Long workspaceId, Long userId);

    /** Üyeleri user bilgileriyle birlikte çeker — liste N+1 önlemi */
    @Query("""
            SELECT wm FROM WorkspaceMember wm
            JOIN FETCH wm.user
            WHERE wm.workspace.id = :workspaceId
            """)
    List<WorkspaceMember> findByWorkspaceIdWithUser(@Param("workspaceId") Long workspaceId);
}

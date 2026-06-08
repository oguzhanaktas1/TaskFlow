package com.example.taskman.board;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BoardRepository extends JpaRepository<Board, Long> {

    @Query("SELECT b FROM Board b JOIN FETCH b.workspace WHERE b.workspace.id = :workspaceId")
    List<Board> findByWorkspaceId(@Param("workspaceId") Long workspaceId);

    @Query("SELECT b FROM Board b JOIN FETCH b.workspace WHERE b.id = :id")
    Optional<Board> findByIdWithWorkspace(@Param("id") Long id);
}

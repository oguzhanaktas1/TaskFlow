package com.example.taskman.board;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BoardColumnRepository extends JpaRepository<BoardColumn, Long> {

    List<BoardColumn> findByBoardIdOrderByPosition(Long boardId);

    boolean existsByBoardId(Long boardId);

    @Query("SELECT MAX(c.position) FROM BoardColumn c WHERE c.board.id = :boardId")
    Optional<Integer> findMaxPositionByBoardId(@Param("boardId") Long boardId);

    @Query("SELECT c FROM BoardColumn c JOIN FETCH c.board b JOIN FETCH b.workspace WHERE c.id = :id")
    Optional<BoardColumn> findByIdWithBoard(@Param("id") Long id);
}

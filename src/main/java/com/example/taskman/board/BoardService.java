package com.example.taskman.board;

import com.example.taskman.board.dto.*;
import com.example.taskman.common.exception.ApiException;
import com.example.taskman.task.Task;
import com.example.taskman.task.TaskMapper;
import com.example.taskman.task.TaskRepository;
import com.example.taskman.task.dto.TaskSummaryResponse;
import com.example.taskman.workspace.Workspace;
import com.example.taskman.workspace.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardRepository boardRepository;
    private final BoardColumnRepository columnRepository;
    private final TaskRepository taskRepository;
    private final WorkspaceRepository workspaceRepository;
    private final BoardMapper boardMapper;
    private final TaskMapper taskMapper;

    @Transactional(readOnly = true)
    public List<BoardSummaryResponse> findByWorkspace(Long workspaceId) {
        return boardMapper.toSummaryList(boardRepository.findByWorkspaceId(workspaceId));
    }

    @Transactional
    public BoardSummaryResponse create(Long workspaceId, CreateBoardRequest req) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> ApiException.notFound("Workspace not found"));

        Board board = Board.builder()
                .workspace(workspace)
                .name(req.name())
                .description(req.description())
                .build();
        board = boardRepository.save(board);

        // Varsayılan kolonlar
        createDefaultColumns(board);

        return boardMapper.toSummary(board);
    }

    @Transactional(readOnly = true)
    public BoardDetailResponse getBoardDetail(Long boardId) {
        Board board = boardRepository.findByIdWithWorkspace(boardId)
                .orElseThrow(() -> ApiException.notFound("Board not found"));

        List<BoardColumn> columns = columnRepository.findByBoardIdOrderByPosition(boardId);
        List<Task> tasks = taskRepository.findByBoardIdWithAssignees(boardId);

        Map<Long, List<TaskSummaryResponse>> tasksByColumn = tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getColumn().getId(),
                        Collectors.mapping(taskMapper::toSummary, Collectors.toList())
                ));

        List<ColumnWithTasksResponse> columnResponses = columns.stream()
                .map(col -> new ColumnWithTasksResponse(
                        col.getId(),
                        col.getName(),
                        col.getPosition(),
                        col.getBoard().getId(),
                        col.getCreatedAt(),
                        tasksByColumn.getOrDefault(col.getId(), List.of())
                ))
                .toList();

        return new BoardDetailResponse(
                board.getId(),
                board.getName(),
                board.getDescription(),
                board.getWorkspace().getId(),
                board.getCreatedAt(),
                columnResponses
        );
    }

    @Transactional
    public BoardSummaryResponse update(Long boardId, UpdateBoardRequest req) {
        Board board = getOrThrow(boardId);
        if (req.name() != null) board.setName(req.name());
        if (req.description() != null) board.setDescription(req.description());
        return boardMapper.toSummary(boardRepository.save(board));
    }

    @Transactional
    public void delete(Long boardId) {
        boardRepository.delete(getOrThrow(boardId));
    }

    // ── Column operations ─────────────────────────────────────────────────

    @Transactional
    public ColumnResponse createColumn(Long boardId, CreateColumnRequest req) {
        Board board = getOrThrow(boardId);
        int nextPos = columnRepository.findMaxPositionByBoardId(boardId)
                .map(max -> max + 1)
                .orElse(1);

        BoardColumn column = BoardColumn.builder()
                .board(board)
                .name(req.name())
                .position(nextPos)
                .build();
        return boardMapper.toColumnResponse(columnRepository.save(column));
    }

    @Transactional
    public ColumnResponse updateColumn(Long columnId, UpdateColumnRequest req) {
        BoardColumn column = getColumnOrThrow(columnId);
        if (req.name() != null) column.setName(req.name());
        if (req.position() != null) column.setPosition(req.position());
        return boardMapper.toColumnResponse(columnRepository.save(column));
    }

    @Transactional
    public void deleteColumn(Long columnId) {
        BoardColumn column = getColumnOrThrow(columnId);
        if (taskRepository.existsByColumnId(columnId)) {
            throw ApiException.conflict("Cannot delete a column that contains tasks");
        }
        columnRepository.delete(column);
    }

    Board getOrThrow(Long boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> ApiException.notFound("Board not found"));
    }

    BoardColumn getColumnOrThrow(Long columnId) {
        return columnRepository.findById(columnId)
                .orElseThrow(() -> ApiException.notFound("Column not found"));
    }

    private void createDefaultColumns(Board board) {
        List<BoardColumn> defaults = List.of(
                BoardColumn.builder().board(board).name("To Do").position(1).build(),
                BoardColumn.builder().board(board).name("In Progress").position(2).build(),
                BoardColumn.builder().board(board).name("Done").position(3).build()
        );
        columnRepository.saveAll(defaults);
    }
}

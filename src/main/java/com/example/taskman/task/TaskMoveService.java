package com.example.taskman.task;

import com.example.taskman.board.BoardColumn;
import com.example.taskman.board.BoardColumnRepository;
import com.example.taskman.common.exception.ApiException;
import com.example.taskman.task.dto.MoveTaskRequest;
import com.example.taskman.task.dto.TaskResponse;
import com.example.taskman.task.event.TaskMovedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskMoveService {

    private static final double STEP    = 1024.0;
    private static final double MIN_GAP = 1e-9;   // bu eşiğin altına düşünce renormalize et

    private final TaskRepository taskRepository;
    private final BoardColumnRepository columnRepository;
    private final TaskMapper taskMapper;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Fractional indexing ile drag-drop taşıma.
     *
     * Algoritma:
     *   position = (beforePos + afterPos) / 2
     *   Gap < MIN_GAP → tüm kolonu 1024, 2048, 3072... olarak yeniden numarala
     */
    @Transactional
    public TaskResponse move(Long taskId, MoveTaskRequest req, Long actorId) {
        Task task = taskRepository.findByIdWithDetails(taskId)
                .orElseThrow(() -> ApiException.notFound("Task not found"));

        BoardColumn targetColumn = columnRepository.findById(req.targetColumnId())
                .orElseThrow(() -> ApiException.notFound("Column not found"));

        if (!targetColumn.getBoard().getId().equals(task.getBoard().getId())) {
            throw ApiException.badRequest("Target column does not belong to this board");
        }

        if (taskId.equals(req.beforeTaskId()) || taskId.equals(req.afterTaskId())) {
            throw ApiException.badRequest("Task cannot reference itself in a move request");
        }

        String fromColumnName = task.getColumn().getName();
        Long fromColumnId = task.getColumn().getId();
        List<Long> assigneeIds = task.getAssignees().stream().map(u -> u.getId()).toList();

        double newPosition = resolvePosition(req);

        task.setColumn(targetColumn);
        task.setPosition(newPosition);
        Task saved = taskRepository.save(task);

        maybeRenormalize(req.targetColumnId());

        eventPublisher.publishEvent(new TaskMovedEvent(
                saved.getId(), saved.getTitle(),
                saved.getBoard().getId(), saved.getBoard().getWorkspace().getId(), actorId,
                fromColumnId, fromColumnName,
                targetColumn.getId(), targetColumn.getName(),
                assigneeIds));

        return taskMapper.toResponse(saved);
    }

    // ── Position hesabı ────────────────────────────────────────────────────

    private double resolvePosition(MoveTaskRequest req) {
        Double beforePos = loadPosition(req.beforeTaskId());
        Double afterPos  = loadPosition(req.afterTaskId());

        if (beforePos == null && afterPos == null) return STEP;          // boş kolon
        if (beforePos == null)                      return afterPos / 2; // en başa ekle
        if (afterPos  == null)                      return beforePos + STEP; // en sona ekle
        return (beforePos + afterPos) / 2.0;                             // ikisi arasına ekle
    }

    private Double loadPosition(Long id) {
        if (id == null) return null;
        return taskRepository.findById(id)
                .map(Task::getPosition)
                .orElseThrow(() -> ApiException.notFound("Referenced task not found: " + id));
    }

    // ── Renormalizasyon ────────────────────────────────────────────────────

    private void maybeRenormalize(Long columnId) {
        List<Task> tasks = taskRepository.findByColumnIdOrderByPosition(columnId);
        if (tasks.size() < 2) return;

        for (int i = 0; i < tasks.size() - 1; i++) {
            if (tasks.get(i + 1).getPosition() - tasks.get(i).getPosition() < MIN_GAP) {
                renormalize(tasks);
                return;
            }
        }
    }

    private void renormalize(List<Task> tasks) {
        log.info("Renormalizing {} tasks in column", tasks.size());
        for (int i = 0; i < tasks.size(); i++) {
            tasks.get(i).setPosition(STEP * (i + 1));
        }
        taskRepository.saveAll(tasks);
    }
}

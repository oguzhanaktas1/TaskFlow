package com.example.taskman.task.dto;

import jakarta.validation.constraints.NotNull;

/**
 * beforeTaskId: hareket edecek pozisyonun üstündeki task (null → en başa ekle)
 * afterTaskId:  hareket edecek pozisyonun altındaki task  (null → en sona ekle)
 * Her ikisi null → boş kolona ekleme
 */
public record MoveTaskRequest(
        @NotNull Long targetColumnId,
        Long beforeTaskId,
        Long afterTaskId
) {}

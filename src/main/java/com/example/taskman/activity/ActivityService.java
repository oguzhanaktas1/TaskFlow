package com.example.taskman.activity;

import com.example.taskman.common.response.PageResponse;
import com.example.taskman.activity.dto.ActivityResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final ActivityMapper activityMapper;
    private final ObjectMapper objectMapper;

    public ActivityService(ActivityRepository activityRepository,
                           ActivityMapper activityMapper,
                           ObjectMapper objectMapper) {
        this.activityRepository = activityRepository;
        this.activityMapper = activityMapper;
        this.objectMapper = objectMapper;
    }

    public PageResponse<ActivityResponse> listByWorkspace(Long workspaceId, int page, int size) {
        var pageable = PageRequest.of(page, size);
        return PageResponse.from(
                activityRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId, pageable)
                        .map(activityMapper::toResponse)
        );
    }

    public PageResponse<ActivityResponse> listByTask(Long taskId, int page, int size) {
        var pageable = PageRequest.of(page, size);
        return PageResponse.from(
                activityRepository.findByTaskIdOrderByCreatedAtDesc(taskId, pageable)
                        .map(activityMapper::toResponse)
        );
    }

    @Transactional
    public void log(Long workspaceId, Long boardId, Long taskId, Long actorId,
                    String action, Map<String, Object> metadata) {
        var log = new ActivityLog();
        log.setWorkspaceId(workspaceId);
        log.setBoardId(boardId);
        log.setTaskId(taskId);
        log.setActorId(actorId);
        log.setAction(action);
        if (metadata != null) {
            try {
                log.setMetadata(objectMapper.writeValueAsString(metadata));
            } catch (Exception e) {
                log.setMetadata("{}");
            }
        }
        activityRepository.save(log);
    }
}

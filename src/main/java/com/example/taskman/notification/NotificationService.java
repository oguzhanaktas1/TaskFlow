package com.example.taskman.notification;

import com.example.taskman.common.exception.ApiException;
import com.example.taskman.common.response.PageResponse;
import com.example.taskman.notification.dto.NotificationResponse;
import com.example.taskman.user.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    public NotificationService(NotificationRepository notificationRepository,
                                NotificationMapper notificationMapper) {
        this.notificationRepository = notificationRepository;
        this.notificationMapper = notificationMapper;
    }

    public PageResponse<NotificationResponse> list(Long userId, boolean unreadOnly, int page, int size) {
        var pageable = PageRequest.of(page, size);
        var result = unreadOnly
                ? notificationRepository.findUnreadByUserId(userId, pageable)
                : notificationRepository.findByUserId(userId, pageable);
        return PageResponse.from(result.map(notificationMapper::toResponse));
    }

    public long countUnread(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    @Transactional
    public NotificationResponse markRead(Long notificationId, Long userId) {
        var notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> ApiException.notFound("Notification not found"));
        if (!notification.getUser().getId().equals(userId)) {
            throw ApiException.forbidden("Not your notification");
        }
        notification.setRead(true);
        return notificationMapper.toResponse(notification);
    }

    @Transactional
    public void markAllRead(Long userId) {
        notificationRepository.markAllReadByUserId(userId);
    }

    @Transactional
    public void save(User user, NotificationType type, String message,
                     Long workspaceId, Long boardId, Long taskId) {
        var n = new Notification();
        n.setUser(user);
        n.setType(type);
        n.setMessage(message);
        n.setWorkspaceId(workspaceId);
        n.setBoardId(boardId);
        n.setTaskId(taskId);
        notificationRepository.save(n);
    }
}

package com.example.taskman.notification;

import com.example.taskman.notification.dto.NotificationResponse;
import org.mapstruct.Mapper;

@Mapper
public interface NotificationMapper {
    NotificationResponse toResponse(Notification notification);
}

package com.example.taskman.attachment;

import com.example.taskman.attachment.dto.AttachmentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface AttachmentMapper {

    @Mapping(source = "task.id", target = "taskId")
    @Mapping(source = "uploadedBy.id", target = "uploadedById")
    @Mapping(source = "uploadedBy.fullName", target = "uploadedByName")
    AttachmentResponse toResponse(Attachment attachment);

    List<AttachmentResponse> toResponseList(List<Attachment> attachments);
}

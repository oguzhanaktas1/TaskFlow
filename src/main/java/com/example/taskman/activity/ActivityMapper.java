package com.example.taskman.activity;

import com.example.taskman.activity.dto.ActivityResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

@Mapper
public abstract class ActivityMapper {

    @Autowired
    protected ObjectMapper objectMapper;

    @Mapping(target = "metadata", source = "metadata", qualifiedByName = "parseMetadata")
    public abstract ActivityResponse toResponse(ActivityLog log);

    @Named("parseMetadata")
    protected Object parseMetadata(String json) {
        if (json == null) return null;
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            return json;
        }
    }
}

package com.example.taskman.websocket.dto;

import java.util.Map;

public record BoardUpdateMessage(String type, Map<String, Object> payload) {}

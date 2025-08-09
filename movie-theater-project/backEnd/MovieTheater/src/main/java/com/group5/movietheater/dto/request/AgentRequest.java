package com.group5.movietheater.dto.request;

/**
 * Request DTO for the AI Agent.
 * Contains the user's message and a unique identifier for the conversation.
 */
public record AgentRequest(
    String message
) {
}
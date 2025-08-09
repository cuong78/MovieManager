package com.group5.movietheater.dto.response;

import java.util.List;
import java.util.Map;

/**
 * Response DTO for the AI Agent.
 * Contains the agent's response message and optional additional data.
 */
public record AgentResponse(
    String message,
    String intent,
    Map<String, Object> data,
    List<String> suggestions
) {
    /**
     * Creates a simple text response with no additional data.
     */
    public static AgentResponse simple(String message) {
        return new AgentResponse(message, "GENERAL_CHAT", null, null);
    }
    
    /**
     * Creates a response with intent classification.
     */
    public static AgentResponse withIntent(String message, String intent) {
        return new AgentResponse(message, intent, null, null);
    }
    
    /**
     * Creates a response with additional data.
     */
    public static AgentResponse withData(String message, String intent, Map<String, Object> data) {
        return new AgentResponse(message, intent, data, null);
    }
    
    /**
     * Creates a response with suggestions for follow-up actions.
     */
    public static AgentResponse withSuggestions(String message, String intent, List<String> suggestions) {
        return new AgentResponse(message, intent, null, suggestions);
    }
    
    /**
     * Creates a complete response with all fields.
     */
    public static AgentResponse complete(String message, String intent, Map<String, Object> data, List<String> suggestions) {
        return new AgentResponse(message, intent, data, suggestions);
    }
}
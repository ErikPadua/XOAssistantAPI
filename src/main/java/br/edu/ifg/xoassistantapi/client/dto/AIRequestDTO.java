package br.edu.ifg.xoassistantapi.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record AIRequestDTO(
        List<MessageDTO> messages,
        double temperature,
        @JsonProperty("max_tokens")
        int maxTokens,
        boolean stream
) {
}

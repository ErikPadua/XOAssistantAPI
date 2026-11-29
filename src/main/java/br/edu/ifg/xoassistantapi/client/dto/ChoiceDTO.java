package br.edu.ifg.xoassistantapi.client.dto;

public record ChoiceDTO(
        int index,
        MessageDTO message,
        String finish_reason
) {
}

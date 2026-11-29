package br.edu.ifg.xoassistantapi.client.dto;

import java.util.List;

public record AIResponseDTO(
        String id,
        String model,
        List<ChoiceDTO> choices
) {
}

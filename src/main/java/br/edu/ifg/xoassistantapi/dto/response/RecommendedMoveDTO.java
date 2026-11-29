package br.edu.ifg.xoassistantapi.dto.response;

public record RecommendedMoveDTO(
        MoveDTO recommendedMove,
        String reason
) {
}

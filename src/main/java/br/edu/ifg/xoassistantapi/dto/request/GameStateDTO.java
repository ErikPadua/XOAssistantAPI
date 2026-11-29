package br.edu.ifg.xoassistantapi.dto.request;

public record GameStateDTO(
        Character[][] board,
        Character player
) {
}

package br.edu.ifg.xoassistantapi.service;


import br.edu.ifg.xoassistantapi.client.AIClient;
import br.edu.ifg.xoassistantapi.client.dto.AIRequestDTO;
import br.edu.ifg.xoassistantapi.client.dto.AIResponseDTO;
import br.edu.ifg.xoassistantapi.client.dto.MessageDTO;
import br.edu.ifg.xoassistantapi.dto.request.GameStateDTO;
import br.edu.ifg.xoassistantapi.dto.response.RecommendedMoveDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AIAssistantService {

    private final AIClient aiClient;
    private final ObjectMapper objectMapper;

    public RecommendedMoveDTO suggestNextMove(GameStateDTO gameStateDTO) {

        try {
            String systemPrompt = """
                Você é um especialista em jogo da velha.
                Analise o estado atual do tabuleiro e recomende uma jogada.

                Retorne exclusivamente um JSON no seguinte formato:

                {
                    "recommendedMove": {
                        "row": 0,
                        "column": 0
                    },
                    "reason": "Justificativa da recomendação."
                }

                As posições começam em 0.
                Não utilize Markdown ou blocos de código.
                """;

            String gameStateJson = objectMapper.writeValueAsString(gameStateDTO);

            String userPrompt = """
                Estado atual da partida:

                %s
                """.formatted(gameStateJson);

            AIRequestDTO request = new AIRequestDTO(
                    List.of(
                            new MessageDTO("system", systemPrompt),
                            new MessageDTO("user", userPrompt)
                    ),
                    0.2,
                    300,
                    false
            );

            AIResponseDTO response = aiClient.sendMessage(request);

            String aiContent = extractAIContent(response);

            String jsonContent = extractJson(aiContent);

            return objectMapper.readValue(jsonContent, RecommendedMoveDTO.class);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Erro ao processar a resposta da IA.",
                    e
            );
        }
    }

    private String extractAIContent(AIResponseDTO response) {

        if (response == null ||
                response.choices() == null ||
                response.choices().isEmpty() ||
                response.choices().getFirst().message() == null) {

            throw new IllegalStateException("A IA retornou uma resposta vazia.");
        }

        String content = response.choices()
                .getFirst()
                .message()
                .content();

        if (content == null || content.isBlank()) {
            throw new IllegalStateException("O conteúdo retornado pela IA está vazio.");
        }

        return content.trim();
    }

    private String extractJson(String content) {

        String cleanedContent = content
                .replaceAll("(?s)<think>.*?</think>", "")
                .trim();

        int start = cleanedContent.indexOf('{');

        if (start == -1) {
            throw new IllegalStateException("A resposta da IA não contém um JSON válido.");
        }

        int depth = 0;
        boolean insideString = false;
        boolean escaped = false;

        for (int i = start; i < cleanedContent.length(); i++) {

            char current = cleanedContent.charAt(i);

            if (insideString) {
                if (escaped) {
                    escaped = false;
                } else if (current == '\\') {
                    escaped = true;
                } else if (current == '"') {
                    insideString = false;
                }

                continue;
            }

            if (current == '"') {
                insideString = true;
            } else if (current == '{') {
                depth++;
            } else if (current == '}') {
                depth--;

                if (depth == 0) {
                    return cleanedContent.substring(start, i + 1);
                }
            }
        }

        throw new IllegalStateException("Não foi possível extrair o JSON da resposta da IA.");
    }

    public AIResponseDTO test() {

        AIRequestDTO request = new AIRequestDTO(
                List.of(
                        new MessageDTO(
                                "user",
                                "Responda apenas: Conexão com a IA estabelecida com sucesso!"
                        )
                ),
                0.7,
                100,
                false
        );

        return aiClient.sendMessage(request);
    }
}

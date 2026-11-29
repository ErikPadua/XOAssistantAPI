package br.edu.ifg.xoassistantapi.controller;

import br.edu.ifg.xoassistantapi.client.dto.AIResponseDTO;
import br.edu.ifg.xoassistantapi.dto.request.GameStateDTO;
import br.edu.ifg.xoassistantapi.dto.response.RecommendedMoveDTO;
import br.edu.ifg.xoassistantapi.service.AIAssistantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
@RequiredArgsConstructor
public class AIAssistantController {

    private final AIAssistantService aiAssistantService;

    @GetMapping("/next-move")
    public ResponseEntity<RecommendedMoveDTO> suggestNextMove(@RequestBody GameStateDTO gameStateDTO) {

        return ResponseEntity.ok(aiAssistantService.suggestNextMove(gameStateDTO));
    }


    @GetMapping("/test")
    public ResponseEntity<AIResponseDTO> test() {

        return ResponseEntity.ok(aiAssistantService.test());
    }
}

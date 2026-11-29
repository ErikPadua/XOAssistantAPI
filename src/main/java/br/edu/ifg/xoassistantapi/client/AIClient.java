package br.edu.ifg.xoassistantapi.client;

import br.edu.ifg.xoassistantapi.client.dto.AIRequestDTO;
import br.edu.ifg.xoassistantapi.client.dto.AIResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "llamafile", url = "${ai.llamafile.base-url}")
public interface AIClient {

    @PostMapping(value = "/v1/chat/completions", consumes = MediaType.APPLICATION_JSON_VALUE)
    AIResponseDTO sendMessage(@RequestBody AIRequestDTO requestDTO);
}

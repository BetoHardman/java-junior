package br.com.betohardman.leads.web;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ControladorInfo {
    @Value("${leads.ambiente}")
    private String ambiente;

    @Value("${leads.versao}")
    private String versao;

    @GetMapping("/info")

    public Map<String, String> info() {
        return Map.of("ambiente", ambiente, "versao", versao);
    }
}

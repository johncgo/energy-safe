package br.com.fiap.energy_safe.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
/**
 * Endpoint utilitario para verificacao de disponibilidade da aplicacao.
 * Mantem uma resposta simples para health-check funcional de acesso publico.
 */
@RestController
@RequestMapping("/whoiam")
@RequiredArgsConstructor
public class WhoiamController {

    @GetMapping
    public String whoiam() {
        return "whoiam";
    }
}

package br.com.sipna.spring.controller;

import br.com.sipna.model.Boletim;
import br.com.sipna.service.BoletimService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/boletim")
public class BoletimController {

    private final BoletimService boletimService = new BoletimService();

    @GetMapping
    public Map<String, Object> boletim(@RequestParam("aluno") String aluno) {
        Boletim boletim = boletimService.gerarBoletim(aluno);
        List<Map<String, Object>> materias = boletim.getFrequenciaPorMateria()
                .entrySet()
                .stream()
                .map(e -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("materia", e.getKey());
                    item.put("frequencia", Double.valueOf(String.format(java.util.Locale.US, "%.2f", e.getValue())));
                    return item;
                })
                .toList();
        return Map.of(
                "aluno", boletim.getAluno(),
                "materias", materias
        );
    }
}

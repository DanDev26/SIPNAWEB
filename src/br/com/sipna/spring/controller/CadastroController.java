package br.com.sipna.spring.controller;

import br.com.sipna.spring.service.SipnaQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CadastroController {

    private final SipnaQueryService queryService;

    public CadastroController(SipnaQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/alunos")
    public List<Map<String, Object>> alunos() {
        return queryService.listarAlunos();
    }

    @GetMapping("/disciplinas")
    public List<Map<String, Object>> disciplinas() {
        return queryService.listarDisciplinas();
    }

    @PostMapping("/aulas")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> registrarAula(@RequestBody Map<String, String> body) {
        int disciplinaId = Integer.parseInt(body.getOrDefault("disciplinaId", "0"));
        int numeroAula = Integer.parseInt(body.getOrDefault("numeroAula", "0"));
        String dataAula = body.getOrDefault("dataAula", "");
        String professor = body.getOrDefault("professor", "");
        String presentes = body.getOrDefault("presentes", "");

        queryService.registrarAula(disciplinaId, numeroAula, dataAula, professor, presentes);

        return Map.of(
                "ok", true,
                "numeroAula", numeroAula
        );
    }

    @GetMapping("/aulas")
    public List<Map<String, Object>> historicoAulas(@RequestParam("professor") String professor) {
        return queryService.historicoAulas(professor);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badRequest(IllegalArgumentException ex) {
        return Map.of("erro", ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> internalError(RuntimeException ex) {
        return Map.of("erro", ex.getMessage());
    }
}

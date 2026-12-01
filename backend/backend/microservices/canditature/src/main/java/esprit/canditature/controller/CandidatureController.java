package esprit.canditature.controller;

import esprit.canditature.dto.*;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.service.ICandidatureService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureController {

    private final ICandidatureService service;
    private final CandidatClient candidatClient;

    public CandidatureController(
            ICandidatureService service,
            CandidatClient candidatClient) {
        this.service = service;
        this.candidatClient = candidatClient;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello Im microservice 3!";
    }

    // Démonstration de la communication synchrone avec Candidat.
    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable Long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/applications")
    public List<CandidatureResponse> findAll(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long jobId) {

        return service.findAll(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    public CandidatureResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping("/applications")
    public ResponseEntity<CandidatureResponse> create(
            @Valid @RequestBody CandidatureRequest request) {

        CandidatureResponse created = service.create(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/applications/{id}")
    public CandidatureResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CandidatureUpdateRequest request) {

        return service.update(id, request);
    }

    @DeleteMapping("/applications/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        service.delete(id);

        return ResponseEntity.noContent().build();
    }
}
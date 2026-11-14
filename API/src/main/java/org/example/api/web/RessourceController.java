package org.example.api.web;

import jakarta.validation.Valid;
import org.example.api.dto.RessourceRequest;
import org.example.api.dto.RessourceResponse;
import org.example.api.service.RessourceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/ressources")
public class RessourceController {

    private final RessourceService ressourceService;

    public RessourceController(RessourceService ressourceService) {
        this.ressourceService = ressourceService;
    }

    @GetMapping
    public List<RessourceResponse> findAll() {
        return ressourceService.findAll();
    }

    @GetMapping("/{id}")
    public RessourceResponse findById(@PathVariable Long id) {
        return ressourceService.findById(id);
    }

    @PostMapping
    public ResponseEntity<RessourceResponse> create(@Valid @RequestBody RessourceRequest request) {
        RessourceResponse response = ressourceService.create(request);
        return ResponseEntity.created(URI.create("/api/ressources/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public RessourceResponse update(@PathVariable Long id, @Valid @RequestBody RessourceRequest request) {
        return ressourceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ressourceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

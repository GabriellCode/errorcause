package com.errorcause.controller;

import com.errorcause.dto.ErrorCauseDtos.KnowledgeEntryRequest;
import com.errorcause.dto.ErrorCauseDtos.KnowledgeEntryResponse;
import com.errorcause.model.ErrorKnowledgeEntry;
import com.errorcause.repository.ErrorKnowledgeRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/knowledge-base")
public class KnowledgeBaseController {

    private final ErrorKnowledgeRepository repository;

    public KnowledgeBaseController(ErrorKnowledgeRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<List<KnowledgeEntryResponse>> listAll() {
        List<KnowledgeEntryResponse> entries = repository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(entries);
    }

    @PostMapping
    public ResponseEntity<KnowledgeEntryResponse> create(@Valid @RequestBody KnowledgeEntryRequest req) {
        ErrorKnowledgeEntry e = new ErrorKnowledgeEntry();
        e.setTitle(req.title().trim());
        e.setErrorType(req.errorType().trim());
        e.setErrorCode(req.errorCode() != null ? req.errorCode().trim() : "");
        e.setStackTag(req.stackTag().trim());
        e.setKeywords(req.keywords().trim());
        e.setRootCause(req.rootCause().trim());
        e.setDebugSteps(req.debugSteps().trim());
        e.setVerificationChecks(req.verificationChecks().trim());
        e = repository.save(e);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(e));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro da base de erros não encontrado.");
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private KnowledgeEntryResponse toDto(ErrorKnowledgeEntry e) {
        return new KnowledgeEntryResponse(
                e.getId(),
                e.getTitle(),
                e.getErrorType(),
                e.getErrorCode(),
                e.getStackTag(),
                e.getKeywords(),
                e.getRootCause(),
                e.getDebugSteps(),
                e.getVerificationChecks(),
                e.getCreatedAt()
        );
    }
}

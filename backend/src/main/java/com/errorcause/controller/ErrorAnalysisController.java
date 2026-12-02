package com.errorcause.controller;

import com.errorcause.dto.ErrorCauseDtos.*;
import com.errorcause.model.ErrorAnalysis;
import com.errorcause.model.User;
import com.errorcause.model.UserSettings;
import com.errorcause.repository.ErrorAnalysisRepository;
import com.errorcause.repository.UserRepository;
import com.errorcause.repository.UserSettingsRepository;
import com.errorcause.security.AuthenticatedUser;
import com.errorcause.service.CorneliusPromptBuilder;
import com.errorcause.service.ErrorParserService;
import com.errorcause.service.KnowledgeBaseService;
import com.errorcause.service.OllamaCorneliusService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/errors")
public class ErrorAnalysisController {

    private final ErrorParserService parserService;
    private final KnowledgeBaseService knowledgeBaseService;
    private final CorneliusPromptBuilder promptBuilder;
    private final OllamaCorneliusService ollamaService;
    private final ErrorAnalysisRepository analysisRepository;
    private final UserRepository userRepository;
    private final UserSettingsRepository settingsRepository;
    private final String defaultOllamaUrl;
    private final String defaultOllamaModel;

    public ErrorAnalysisController(
            ErrorParserService parserService,
            KnowledgeBaseService knowledgeBaseService,
            CorneliusPromptBuilder promptBuilder,
            OllamaCorneliusService ollamaService,
            ErrorAnalysisRepository analysisRepository,
            UserRepository userRepository,
            UserSettingsRepository settingsRepository,
            @Value("${errorcause.ollama.base-url}") String defaultOllamaUrl,
            @Value("${errorcause.ollama.default-model}") String defaultOllamaModel) {
        this.parserService = parserService;
        this.knowledgeBaseService = knowledgeBaseService;
        this.promptBuilder = promptBuilder;
        this.ollamaService = ollamaService;
        this.analysisRepository = analysisRepository;
        this.userRepository = userRepository;
        this.settingsRepository = settingsRepository;
        this.defaultOllamaUrl = defaultOllamaUrl;
        this.defaultOllamaModel = defaultOllamaModel;
    }

    @PostMapping("/analyze")
    public ResponseEntity<AnalyzeErrorResponse> analyze(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody AnalyzeErrorRequest request) {

        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado."));

        UserSettings settings = settingsRepository.findById(user.getId()).orElse(null);
        String ollamaUrl = settings != null ? settings.getOllamaBaseUrl() : defaultOllamaUrl;
        String ollamaModel = (request.modelOverride() != null && !request.modelOverride().isBlank())
                ? request.modelOverride().trim()
                : (settings != null ? settings.getOllamaModel() : defaultOllamaModel);

        String stack = (request.environmentStack() != null && !request.environmentStack().isBlank())
                ? request.environmentStack().trim()
                : (settings != null && settings.getDefaultStack() != null ? settings.getDefaultStack() : "");

        ErrorParserService.ParsedErrorDetails parsed = parserService.parse(request.errorText());
        List<KnowledgeBaseService.MatchedEntry> matches = knowledgeBaseService.findSimilarErrors(request.errorText(), stack, 3);
        String formattedKb = knowledgeBaseService.formatForPrompt(matches);
        String kbSummary = knowledgeBaseService.summarizeMatches(matches);

        String prompt = promptBuilder.buildPrompt(stack, formattedKb, request.errorText());
        OllamaCorneliusService.CorneliusResult result = ollamaService.askCornelius(prompt, ollamaUrl, ollamaModel);

        ErrorAnalysis entity = new ErrorAnalysis();
        entity.setUser(user);
        entity.setRawError(request.errorText());
        entity.setEnvironmentStack(stack);
        entity.setParsedType(parsed.type());
        entity.setParsedMessage(parsed.message());
        entity.setParsedFile(parsed.file());
        entity.setParsedLine(parsed.line());
        entity.setParsedCode(parsed.code());
        entity.setPossibleReasons(String.join("||", parsed.possibleReasons()));
        entity.setMatchedFromKb(!matches.isEmpty());
        entity.setMatchedKbSummary(kbSummary);
        entity.setCorneliusResponse(result.responseText());
        entity.setModelUsed(result.modelUsed());
        entity.setEngineLabel(result.engineLabel());
        entity = analysisRepository.save(entity);

        List<MatchedKbItemDto> matchDtos = matches.stream()
                .map(m -> new MatchedKbItemDto(
                        m.entry().getId(),
                        m.entry().getTitle(),
                        m.entry().getErrorType(),
                        m.entry().getStackTag(),
                        m.score()
                ))
                .toList();

        return ResponseEntity.ok(toResponse(entity, matchDtos, result.ollamaOnline()));
    }

    @GetMapping("/history")
    public ResponseEntity<List<AnalyzeErrorResponse>> history(@AuthenticationPrincipal AuthenticatedUser principal) {
        List<AnalyzeErrorResponse> list = analysisRepository.findByUserIdOrderByCreatedAtDesc(principal.getId())
                .stream()
                .map(e -> toResponse(e, List.of(), true))
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/history/{id}")
    public ResponseEntity<AnalyzeErrorResponse> getOne(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID id) {
        ErrorAnalysis entity = analysisRepository.findByIdAndUserId(id, principal.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Análise não encontrada."));
        return ResponseEntity.ok(toResponse(entity, List.of(), true));
    }

    @DeleteMapping("/history/{id}")
    public ResponseEntity<Void> deleteOne(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable UUID id) {
        ErrorAnalysis entity = analysisRepository.findByIdAndUserId(id, principal.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Análise não encontrada."));
        analysisRepository.delete(entity);
        return ResponseEntity.noContent().build();
    }

    private AnalyzeErrorResponse toResponse(ErrorAnalysis e, List<MatchedKbItemDto> matches, boolean ollamaOnline) {
        List<String> reasons = (e.getPossibleReasons() == null || e.getPossibleReasons().isBlank())
                ? parserService.defaultReasons()
                : Arrays.stream(e.getPossibleReasons().split("\\|\\|")).filter(s -> !s.isBlank()).toList();

        return new AnalyzeErrorResponse(
                e.getId(),
                e.getRawError(),
                e.getEnvironmentStack(),
                new ErrorDetailsDto(
                        e.getParsedType(),
                        e.getParsedMessage(),
                        e.getParsedFile(),
                        e.getParsedLine(),
                        e.getParsedCode()
                ),
                reasons,
                e.isMatchedFromKb(),
                matches,
                e.getMatchedKbSummary(),
                e.getCorneliusResponse(),
                e.getModelUsed(),
                e.getEngineLabel(),
                ollamaOnline,
                e.getCreatedAt()
        );
    }
}

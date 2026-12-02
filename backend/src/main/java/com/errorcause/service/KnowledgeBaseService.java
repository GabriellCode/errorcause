package com.errorcause.service;

import com.errorcause.model.ErrorKnowledgeEntry;
import com.errorcause.repository.ErrorKnowledgeRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseService {

    private final ErrorKnowledgeRepository repository;

    public KnowledgeBaseService(ErrorKnowledgeRepository repository) {
        this.repository = repository;
    }

    public record MatchedEntry(ErrorKnowledgeEntry entry, int score) {}

    public List<MatchedEntry> findSimilarErrors(String rawError, String stackContext, int limit) {
        if (rawError == null || rawError.isBlank()) {
            return List.of();
        }

        String lowerError = rawError.toLowerCase(Locale.ROOT);
        String lowerStack = stackContext == null ? "" : stackContext.toLowerCase(Locale.ROOT);
        Set<String> errorTokens = tokenize(lowerError + " " + lowerStack);

        List<ErrorKnowledgeEntry> all = repository.findAll();
        List<MatchedEntry> scored = new ArrayList<>();

        for (ErrorKnowledgeEntry entry : all) {
            int score = 0;

            String type = safeLower(entry.getErrorType());
            if (!type.isBlank() && lowerError.contains(type)) {
                score += 12;
            }

            String code = safeLower(entry.getErrorCode());
            if (!code.isBlank() && !code.equals("—") && lowerError.contains(code)) {
                score += 10;
            }

            String stackTag = safeLower(entry.getStackTag());
            if (!stackTag.isBlank() && (lowerStack.contains(stackTag) || lowerError.contains(stackTag))) {
                score += 3;
            }

            if (entry.getKeywords() != null) {
                for (String kw : entry.getKeywords().split(",")) {
                    String k = kw.trim().toLowerCase(Locale.ROOT);
                    if (k.length() >= 3 && lowerError.contains(k)) {
                        score += 5;
                    }
                }
            }

            Set<String> titleTokens = tokenize(safeLower(entry.getTitle()));
            for (String tok : titleTokens) {
                if (tok.length() >= 4 && errorTokens.contains(tok)) {
                    score += 2;
                }
            }

            if (score >= 8) {
                scored.add(new MatchedEntry(entry, score));
            }
        }

        return scored.stream()
                .sorted(Comparator.comparingInt(MatchedEntry::score).reversed())
                .limit(limit)
                .toList();
    }

    public String formatForPrompt(List<MatchedEntry> matches) {
        if (matches == null || matches.isEmpty()) {
            return "Nenhum registro relevante encontrado na base de erros local.";
        }

        StringBuilder sb = new StringBuilder();
        int idx = 1;
        for (MatchedEntry m : matches) {
            ErrorKnowledgeEntry e = m.entry();
            sb.append("[Registro #").append(idx++).append(" | Relevância: ").append(m.score()).append("]\n");
            sb.append("Título: ").append(e.getTitle()).append("\n");
            sb.append("Tipo: ").append(e.getErrorType());
            if (e.getErrorCode() != null && !e.getErrorCode().isBlank()) {
                sb.append(" | Código: ").append(e.getErrorCode());
            }
            sb.append(" | Stack: ").append(e.getStackTag()).append("\n");
            sb.append("Causa conhecida: ").append(e.getRootCause()).append("\n");
            sb.append("Passos de debug/correção: ").append(e.getDebugSteps()).append("\n");
            sb.append("Verificações extras: ").append(e.getVerificationChecks()).append("\n\n");
        }
        return sb.toString().trim();
    }

    public String summarizeMatches(List<MatchedEntry> matches) {
        if (matches == null || matches.isEmpty()) {
            return "";
        }
        return matches.stream()
                .map(m -> m.entry().getTitle() + " (" + m.entry().getStackTag() + ")")
                .collect(Collectors.joining(" | "));
    }

    private Set<String> tokenize(String text) {
        if (text == null || text.isBlank()) return Set.of();
        return Arrays.stream(text.split("[^a-z0-9_]+"))
                .filter(s -> s.length() >= 3)
                .collect(Collectors.toSet());
    }

    private String safeLower(String val) {
        return val == null ? "" : val.toLowerCase(Locale.ROOT).trim();
    }
}

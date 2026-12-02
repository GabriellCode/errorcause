package com.errorcause;

import com.errorcause.service.CorneliusPromptBuilder;
import com.errorcause.service.ErrorParserService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ErrorCauseCoreTests {

    @Test
    void shouldParseJavaStackTraceCorrectly() {
        ErrorParserService parser = new ErrorParserService();
        String trace = """
                java.lang.NullPointerException: Cannot invoke "UserRepository.findByEmail(String)" because "this.userRepository" is null
                \tat com.errorcause.service.AuthService.authenticate(AuthService.java:47)
                \tat com.errorcause.controller.AuthController.login(AuthController.java:31)
                """;

        ErrorParserService.ParsedErrorDetails details = parser.parse(trace);

        assertEquals("NullPointerException", details.type());
        assertTrue(details.message().contains("this.userRepository"));
        assertEquals("AuthService.java", details.file());
        assertEquals("47", details.line());
        assertTrue(details.possibleReasons().stream().anyMatch(r -> r.toLowerCase().contains("nula")));
    }

    @Test
    void shouldBuildExactCorneliusPromptTemplate() {
        CorneliusPromptBuilder builder = new CorneliusPromptBuilder();
        String prompt = builder.buildPrompt(
                "Java 22 / Spring Boot",
                "[Registro #1] NullPointerException",
                "java.lang.NullPointerException: test"
        );

        assertTrue(prompt.contains("Você é um assistente técnico especialista em depuração e diagnóstico de software."));
        assertTrue(prompt.contains("REGRAS ESTRITAS:"));
        assertTrue(prompt.contains("FORMATO DE RESPOSTA:"));
        assertTrue(prompt.contains("Java 22 / Spring Boot"));
        assertTrue(prompt.contains("[Registro #1] NullPointerException"));
        assertTrue(prompt.contains("java.lang.NullPointerException: test"));
        assertFalse(prompt.contains("{{AMBIENTE_OU_STACK}}"));
        assertFalse(prompt.contains("{{BASE_DE_ERROS_RECUPERADA}}"));
        assertFalse(prompt.contains("{{MENSAGEM_DE_ERRO}}"));
    }
}

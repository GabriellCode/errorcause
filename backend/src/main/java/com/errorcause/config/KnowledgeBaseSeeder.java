package com.errorcause.config;

import com.errorcause.model.ErrorKnowledgeEntry;
import com.errorcause.repository.ErrorKnowledgeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KnowledgeBaseSeeder implements CommandLineRunner {

    private final ErrorKnowledgeRepository repository;

    public KnowledgeBaseSeeder(ErrorKnowledgeRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        List<ErrorKnowledgeEntry> seeds = List.of(
                entry(
                        "NullPointerException ao invocar método em objeto nulo",
                        "NullPointerException",
                        "JAVA_NPE",
                        "Java / Spring Boot",
                        "nullpointerexception,cannot invoke,because,is null",
                        "Tentativa de acessar um método ou atributo de uma referência nula — muito comum quando uma dependência Spring não foi injetada corretamente ou um retorno de repositório/DTO veio nulo.",
                        "1. Verifique a linha exata indicada no primeiro frame do seu pacote no stack trace. 2. Confirme se o campo está anotado/injetado via construtor e se a classe é gerenciada pelo Spring (@Service, @Component). 3. Adicione validação explícita ou Optional antes de desreferenciar o objeto.",
                        "Cheque se a classe foi instanciada manualmente com 'new' em vez de injeção de dependência e se o dado realmente existe no banco."
                ),
                entry(
                        "Falha de injeção de dependência no Spring (NoSuchBeanDefinition / UnsatisfiedDependency)",
                        "UnsatisfiedDependencyException",
                        "SPRING_DI",
                        "Java / Spring Boot",
                        "unsatisfieddependencyexception,nosuchbeandefinitionexception,required a bean of type,could not be found",
                        "O container do Spring não encontrou um bean compatível para injetar na classe solicitada (falta de anotação de estereótipo, pacote fora do ComponentScan ou dependência faltando no pom.xml).",
                        "1. Confira se a classe alvo possui @Service, @Repository, @Component ou @Bean em uma classe @Configuration. 2. Verifique se o pacote da classe está abaixo do pacote raiz da classe anotada com @SpringBootApplication. 3. Se houver múltiplas implementações, use @Qualifier ou @Primary.",
                        "Confirme no pom.xml se o starter correspondente está presente e execute 'mvn clean compile'."
                ),
                entry(
                        "Erro de conexão com PostgreSQL (PSQLException / Connection refused)",
                        "PSQLException",
                        "08001",
                        "PostgreSQL",
                        "psqlexception,connection refused,connection to localhost,failed to obtain jdbc connection,hikari",
                        "A aplicação não conseguiu abrir conexão TCP com o servidor PostgreSQL na porta e host configurados em spring.datasource.url.",
                        "1. Verifique se o serviço PostgreSQL ou container Docker está em execução. 2. Confirme host, porta (ex.: 5432 ou 5434), nome do banco, usuário e senha no application.yml / variáveis de ambiente. 3. Teste conectividade de rede local na porta configurada.",
                        "Valide se não existe outro serviço ocupando a porta ou firewall bloqueando conexões locais."
                ),
                entry(
                        "Violação de chave única no PostgreSQL (Duplicate key value)",
                        "DataIntegrityViolationException",
                        "23505",
                        "PostgreSQL",
                        "23505,duplicate key value violates unique constraint,dataintegrityviolationexception,unique constraint",
                        "Tentativa de inserir ou atualizar um registro com valor já existente em uma coluna com restrição UNIQUE (ex.: e-mail ou chave primária duplicada).",
                        "1. Identifique o nome da constraint na mensagem de erro. 2. Verifique no serviço se há checagem prévia (existsBy...) antes do save. 3. Retorne HTTP 409 Conflict de forma controlada ao cliente em vez de deixar estourar 500.",
                        "Confira se a sequência (SERIAL/IDENTITY) não ficou dessincronizada após inserts manuais."
                ),
                entry(
                        "Token JWT inválido, expirado ou JTI revogado (401 Unauthorized)",
                        "ExpiredJwtException",
                        "401",
                        "Spring Security / JWT",
                        "expiredjwtexception,signatureexception,malformedjwtexception,unauthorized,401,jti,bearer",
                        "O token JWT enviado no header Authorization está ausente, expirado, assinado com chave diferente ou teve seu JTI revogado após logout.",
                        "1. Confirme se o header 'Authorization: Bearer <token>' está sendo enviado sem espaços extras. 2. Verifique se o usuário fez logout (JTI marcado como revogado na tabela jwt_tokens). 3. Faça novo login para gerar um novo JWT/JTI e confira se JWT_SECRET não mudou entre reinicializações.",
                        "Inspecione o relógio do servidor e o valor configurado em errorcause.jwt.expiration-ms."
                ),
                entry(
                        "Bloqueio de CORS entre Frontend React e Backend Spring Boot",
                        "CorsError",
                        "CORS",
                        "React / Spring Boot",
                        "cors,access-control-allow-origin,blocked by cors policy,preflight",
                        "O navegador bloqueou a requisição cross-origin porque a origem do frontend (ex.: http://localhost:5173) não está liberada na configuração CORS do Spring Security.",
                        "1. Adicione a origem exata (protocolo + host + porta) em CorsConfigurationSource no Spring Security. 2. Garanta que o método OPTIONS esteja liberado em authorizeHttpRequests. 3. Inclua Authorization e Content-Type em allowedHeaders.",
                        "Verifique no DevTools (aba Network) o cabeçalho Origin enviado e a resposta do preflight OPTIONS."
                ),
                entry(
                        "React TypeError: Cannot read properties of undefined / null",
                        "TypeError",
                        "JS_TYPE_ERROR",
                        "React / Node.js",
                        "cannot read properties of undefined,cannot read properties of null,is undefined,typeerror",
                        "Um componente React tentou acessar uma propriedade ou executar .map() em um estado que ainda está undefined/null antes do retorno da API.",
                        "1. Inicialize o estado com valor seguro (ex.: useState([]) ou useState(null) com guarda condicional). 2. Use optional chaining (dados?.itens) antes de acessar propriedades aninhadas. 3. Valide o formato exato do JSON retornado pelo backend.",
                        "Inspecione o payload real da requisição na aba Network do navegador."
                ),
                entry(
                        "Porta já em uso (EADDRINUSE / Web server failed to start)",
                        "PortInUseException",
                        "EADDRINUSE",
                        "Node.js / Spring Boot",
                        "eaddrinuse,address already in use,port 8080 was already in use,port 5173,failed to start",
                        "Outro processo já está escutando na mesma porta TCP que a aplicação tentou abrir.",
                        "1. Identifique o processo ocupando a porta (no Windows: 'netstat -ano | findstr :8080'). 2. Encerre o processo duplicado ou altere a porta via SERVER_PORT / --port. 3. Reinicie a aplicação.",
                        "Verifique se não há uma instância antiga do servidor rodando em outro terminal."
                ),
                entry(
                        "Erro de sintaxe JSON / Unexpected token no fetch ou API",
                        "SyntaxError",
                        "JSON_SYNTAX",
                        "React / Node.js",
                        "unexpected token,is not valid json,syntaxerror,json.parse,unexpected end of json",
                        "O código tentou executar response.json() sobre uma resposta vazia (204) ou HTML/texto de erro retornado pelo servidor/proxy.",
                        "1. Verifique response.ok e o cabeçalho Content-Type antes de chamar response.json(). 2. Inspecione o corpo bruto retornado na aba Network (pode ser página 404/502 ou erro não JSON). 3. Confira se a URL base da API está apontando para o backend correto.",
                        "Teste o endpoint diretamente com curl/Insomnia para confirmar o payload."
                ),
                entry(
                        "JavaFX: Not on FX application thread",
                        "IllegalStateException",
                        "JAVAFX_THREAD",
                        "JavaFX",
                        "not on fx application thread,javafx,illegalstateexception,platform.runlater",
                        "Um componente da interface JavaFX foi atualizado diretamente a partir de uma thread secundária (ex.: callback de chamada HTTP assíncrona).",
                        "1. Envolva qualquer atualização de nós/Labels/TextAreas/ListViews em Platform.runLater(() -> { ... }). 2. Use javafx.concurrent.Task ou CompletableFuture para chamadas HTTP e só atualize a UI no callback dentro de Platform.runLater.",
                        "Revise listeners e callbacks de HttpClient assíncrono que alteram ObservableList ligada à UI."
                ),
                entry(
                        "JavaFX: Runtime components are missing",
                        "RuntimeException",
                        "JAVAFX_RUNTIME",
                        "JavaFX",
                        "javafx runtime components are missing,required to run this application,openjfx",
                        "A classe principal estende javafx.application.Application e foi iniciada diretamente sem o module-path do JavaFX ou sem uma classe Launcher intermediária.",
                        "1. Execute usando o plugin Maven 'mvn javafx:run'. 2. Ou crie uma classe Launcher separada com método main chamando Application.launch(SuaApp.class, args) sem estender Application diretamente.",
                        "Verifique se a versão do OpenJFX no pom.xml é compatível com a versão do JDK instalada."
                ),
                entry(
                        "Ollama indisponível ou modelo não encontrado (404 / Connection refused)",
                        "ConnectException",
                        "OLLAMA_OFFLINE",
                        "Ollama / Cornelius",
                        "11434,ollama,model not found,connection refused,connectexception",
                        "O daemon local do Ollama não está rodando na porta 11434 ou o modelo configurado ainda não foi baixado localmente.",
                        "1. Verifique se o Ollama está em execução acessando http://localhost:11434/api/tags. 2. Liste modelos instalados com 'ollama list'. 3. Caso o modelo configurado não apareça, execute 'ollama pull <nome-do-modelo>' ou troque o modelo na tela de Configurações.",
                        "Confirme se OLLAMA_BASE_URL não aponta para um host/porta diferente."
                ),
                entry(
                        "Módulo não encontrado no Node.js / Vite (Cannot find module)",
                        "Error",
                        "MODULE_NOT_FOUND",
                        "React / Node.js",
                        "cannot find module,module not found,failed to resolve import,enoent",
                        "Dependência não instalada no node_modules ou caminho de importação relativo/case-sensitive incorreto.",
                        "1. Execute 'npm install' na pasta do projeto frontend. 2. Confira o nome exato do pacote no package.json e a grafia (maiúsculas/minúsculas) do arquivo importado. 3. Reinicie o servidor de desenvolvimento Vite.",
                        "Apague node_modules e rode 'npm ci' caso haja instalação corrompida."
                ),
                entry(
                        "Erro de serialização / LazyInitializationException no Hibernate",
                        "LazyInitializationException",
                        "HIBERNATE_LAZY",
                        "Java / Spring Boot",
                        "lazyinitializationexception,could not initialize proxy,no session,hibernate",
                        "Uma associação LAZY de uma entidade JPA foi acessada fora de uma transação ativa (geralmente durante serialização Jackson no Controller).",
                        "1. Retorne DTOs (records) montados dentro de um método @Transactional(readOnly = true) em vez de expor entidades JPA diretamente. 2. Use JOIN FETCH na consulta JPQL quando precisar carregar o relacionamento.",
                        "Confirme se spring.jpa.open-in-view está false e mapeie apenas os campos necessários no DTO."
                )
        );

        repository.saveAll(seeds);
    }

    private ErrorKnowledgeEntry entry(
            String title,
            String errorType,
            String errorCode,
            String stackTag,
            String keywords,
            String rootCause,
            String debugSteps,
            String verificationChecks) {
        ErrorKnowledgeEntry e = new ErrorKnowledgeEntry();
        e.setTitle(title);
        e.setErrorType(errorType);
        e.setErrorCode(errorCode);
        e.setStackTag(stackTag);
        e.setKeywords(keywords);
        e.setRootCause(rootCause);
        e.setDebugSteps(debugSteps);
        e.setVerificationChecks(verificationChecks);
        return e;
    }
}

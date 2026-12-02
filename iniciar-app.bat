@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
title ErrorCause - Iniciar Aplicativo Desktop (JavaFX)

cd /d "%~dp0"

echo ========================================================
echo   ErrorCause - Iniciando Aplicativo Desktop (JavaFX)
echo   Motor: Cornelius AI (via Ollama Local)
echo ========================================================
echo.

echo [1/4] Verificando banco de dados PostgreSQL (Docker)...
docker compose up -d
if errorlevel 1 (
    echo [AVISO] Nao foi possivel iniciar o Docker Compose automaticamente.
    echo         Verifique se o Docker Desktop esta aberto ou se o PostgreSQL esta ativo na porta 5434.
)

echo.
echo [2/4] Verificando Backend Spring Boot (porta 8085)...
powershell -NoProfile -Command "try { $r = Invoke-WebRequest -UseBasicParsing -Uri 'http://localhost:8085/api/health' -TimeoutSec 2; if ($r.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }"
if %errorlevel%==0 (
    echo [OK] Backend Spring Boot ja esta em execucao na porta 8085.
) else (
    echo [INFO] Iniciando Backend Spring Boot em nova janela...
    start "ErrorCause Backend (Spring Boot - 8085)" /D "%~dp0backend" cmd /k mvn.cmd spring-boot:run
    echo Aguardando o Backend ficar pronto na porta 8085...
    for /L %%i in (1,1,45) do (
        powershell -NoProfile -Command "try { $r = Invoke-WebRequest -UseBasicParsing -Uri 'http://localhost:8085/api/health' -TimeoutSec 2; if ($r.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }"
        if !errorlevel!==0 goto backend_ready
        timeout /t 1 /nobreak >nul
    )
    echo [AVISO] O backend ainda esta inicializando; aguarde alguns segundos antes de fazer login no app.
)

:backend_ready
echo [OK] Backend disponivel em http://localhost:8085/api

echo.
echo [3/4] Verificando Ollama Local (Cornelius AI)...
powershell -NoProfile -Command "try { $r = Invoke-WebRequest -UseBasicParsing -Uri 'http://localhost:11434/api/tags' -TimeoutSec 2; if ($r.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }"
if %errorlevel%==0 (
    echo [OK] Ollama Local detectado em http://localhost:11434
) else (
    echo [AVISO] Ollama Local nao respondeu em http://localhost:11434.
    echo         Abra o Ollama para o Cornelius analisar os erros localmente.
)

echo.
echo [4/4] Abrindo Aplicativo Desktop ErrorCause (JavaFX)...
cd /d "%~dp0desktop"
call mvn.cmd javafx:run

if errorlevel 1 (
    echo.
    echo [ERRO] O aplicativo JavaFX foi encerrado com erro.
    pause
)

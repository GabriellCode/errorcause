@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
title ErrorCause - Iniciar Site (React + Backend)

cd /d "%~dp0"

echo ========================================================
echo   ErrorCause - Iniciando Site Web (React.js)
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
    echo [AVISO] O backend ainda esta inicializando; o site abrira mesmo assim.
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
echo [4/4] Iniciando Site Web React (Vite - porta 5173)...
if not exist "%~dp0frontend\node_modules" (
    echo [INFO] Instalando dependencias do frontend...
    pushd "%~dp0frontend"
    call npm.cmd install
    popd
)

start "ErrorCause Site Web (React - 5173)" /D "%~dp0frontend" cmd /k npm.cmd run dev
timeout /t 3 /nobreak >nul
start "" "http://localhost:5173"

echo.
echo ========================================================
echo   Site iniciado em: http://localhost:5173
echo   API Backend em:   http://localhost:8085/api
echo ========================================================
echo.
pause

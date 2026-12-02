import React, { useEffect, useState } from 'react';
import {
  Search,
  Clock,
  Settings,
  Database,
  LogOut,
  Cpu,
  Sparkles,
  Copy,
  Check,
  Trash2,
  Plus,
  RefreshCw,
  Shield,
  AlertCircle,
  CheckCircle2,
  Terminal,
  Loader2,
  BookOpen,
} from 'lucide-react';
import { api, clearSession, getStoredToken, getStoredUser } from './api';
import { ErrorCauseMark, WaitingDocumentIllustration } from './components/ErrorCauseLogo';
import AuthScreen from './components/AuthScreen';
import CorneliusResponseView from './components/CorneliusResponseView';

const DEFAULT_POSSIBLE_REASONS = [
  'Erro de sintaxe',
  'Dependência ausente',
  'Variável indefinida',
  'Permissão negada',
  'Falha na requisição',
];

const SAMPLE_ERRORS = [
  {
    label: 'Java NullPointerException',
    stack: 'Java 22 / Spring Boot 3',
    text: `java.lang.NullPointerException: Cannot invoke "com.errorcause.repository.UserRepository.findByEmail(String)" because "this.userRepository" is null
\tat com.errorcause.service.AuthService.authenticate(AuthService.java:47)
\tat com.errorcause.controller.AuthController.login(AuthController.java:31)`,
  },
  {
    label: 'PostgreSQL Connection Refused',
    stack: 'Spring Boot / PostgreSQL',
    text: `org.postgresql.util.PSQLException: Connection to localhost:5432 refused. Check that the hostname and port are correct and that the postmaster is accepting TCP/IP connections.
\tat org.postgresql.core.v3.ConnectionFactoryImpl.openConnectionImpl(ConnectionFactoryImpl.java:342)
SQLState: 08001`,
  },
  {
    label: 'React TypeError',
    stack: 'React 18 / Node.js',
    text: `TypeError: Cannot read properties of undefined (reading 'map')
    at HistoryList (src/components/HistoryList.jsx:24:18)
    at renderWithHooks (node_modules/react-dom/cjs/react-dom.development.js:15486:18)`,
  },
  {
    label: 'JavaFX Thread Error',
    stack: 'JavaFX 22',
    text: `java.lang.IllegalStateException: Not on FX application thread; currentThread = HttpClient-1-Worker-0
\tat javafx.graphics/com.sun.javafx.tk.Toolkit.checkFxUserThread(Toolkit.java:295)
\tat com.errorcause.desktop.MainController.updateResult(MainController.java:118)`,
  },
];

export default function App() {
  const [user, setUser] = useState(() => (getStoredToken() ? getStoredUser() : null));
  const [health, setHealth] = useState(null);
  const [activeTab, setActiveTab] = useState('analyze');

  // Analyzer state
  const [errorText, setErrorText] = useState('');
  const [environmentStack, setEnvironmentStack] = useState('Java / Spring Boot / React / PostgreSQL');
  const [analyzing, setAnalyzing] = useState(false);
  const [analyzeError, setAnalyzeError] = useState('');
  const [currentAnalysis, setCurrentAnalysis] = useState(null);
  const [copied, setCopied] = useState(false);

  // History state
  const [history, setHistory] = useState([]);
  const [loadingHistory, setLoadingHistory] = useState(false);

  // Knowledge base state
  const [kbEntries, setKbEntries] = useState([]);
  const [loadingKb, setLoadingKb] = useState(false);
  const [showKbForm, setShowKbForm] = useState(false);
  const [kbForm, setKbForm] = useState({
    title: '',
    errorType: '',
    errorCode: '',
    stackTag: '',
    keywords: '',
    rootCause: '',
    debugSteps: '',
    verificationChecks: '',
  });
  const [savingKb, setSavingKb] = useState(false);

  // Settings state
  const [settings, setSettings] = useState(null);
  const [settingsForm, setSettingsForm] = useState({
    ollamaBaseUrl: 'http://localhost:11434',
    ollamaModel: 'llama3.2:latest',
    defaultStack: 'Java / Spring Boot / React / PostgreSQL',
  });
  const [sessions, setSessions] = useState([]);
  const [savingSettings, setSavingSettings] = useState(false);
  const [settingsMsg, setSettingsMsg] = useState('');

  useEffect(() => {
    api
      .health()
      .then((h) => setHealth(h))
      .catch(() => setHealth(null));
  }, []);

  useEffect(() => {
    if (!user) return;
    api
      .me()
      .then((me) => setUser(me))
      .catch(() => {
        clearSession();
        setUser(null);
      });

    loadSettings();
    loadHistory();
    loadKnowledgeBase();
  }, [user?.id]);

  async function loadHistory() {
    setLoadingHistory(true);
    try {
      const data = await api.getHistory();
      setHistory(data || []);
    } catch {
      // ignore if unauthorized
    } finally {
      setLoadingHistory(false);
    }
  }

  async function loadKnowledgeBase() {
    setLoadingKb(true);
    try {
      const data = await api.getKnowledgeBase();
      setKbEntries(data || []);
    } catch {
      // ignore
    } finally {
      setLoadingKb(false);
    }
  }

  async function loadSettings() {
    try {
      const [s, sess] = await Promise.all([api.getSettings(), api.sessions()]);
      setSettings(s);
      setSettingsForm({
        ollamaBaseUrl: s.ollamaBaseUrl || 'http://localhost:11434',
        ollamaModel: s.ollamaModel || 'llama3.2:latest',
        defaultStack: s.defaultStack || '',
      });
      if (s.defaultStack) {
        setEnvironmentStack(s.defaultStack);
      }
      setSessions(sess || []);
    } catch {
      // ignore
    }
  }

  async function handleAnalyze(e) {
    e?.preventDefault();
    if (!errorText.trim()) {
      setAnalyzeError('Cole a mensagem de erro ou stack trace antes de iniciar a análise.');
      return;
    }

    setAnalyzeError('');
    setAnalyzing(true);
    try {
      const result = await api.analyzeError({
        errorText,
        environmentStack,
      });
      setCurrentAnalysis(result);
      setHistory((prev) => [result, ...prev]);
    } catch (err) {
      if (err.status === 401) {
        setUser(null);
      } else {
        setAnalyzeError(err.message || 'Erro ao analisar log com o Cornelius.');
      }
    } finally {
      setAnalyzing(false);
    }
  }

  async function handleDeleteHistory(id) {
    try {
      await api.deleteHistoryItem(id);
      setHistory((prev) => prev.filter((item) => item.id !== id));
      if (currentAnalysis?.id === id) {
        setCurrentAnalysis(null);
      }
    } catch (err) {
      alert(err.message);
    }
  }

  async function handleCreateKb(e) {
    e.preventDefault();
    setSavingKb(true);
    try {
      const created = await api.createKnowledgeEntry(kbForm);
      setKbEntries((prev) => [created, ...prev]);
      setKbForm({
        title: '',
        errorType: '',
        errorCode: '',
        stackTag: '',
        keywords: '',
        rootCause: '',
        debugSteps: '',
        verificationChecks: '',
      });
      setShowKbForm(false);
    } catch (err) {
      alert(err.message);
    } finally {
      setSavingKb(false);
    }
  }

  async function handleDeleteKb(id) {
    try {
      await api.deleteKnowledgeEntry(id);
      setKbEntries((prev) => prev.filter((e) => e.id !== id));
    } catch (err) {
      alert(err.message);
    }
  }

  async function handleSaveSettings(e) {
    e.preventDefault();
    setSavingSettings(true);
    setSettingsMsg('');
    try {
      const updated = await api.updateSettings(settingsForm);
      setSettings(updated);
      if (updated.defaultStack) setEnvironmentStack(updated.defaultStack);
      setSettingsMsg('Configurações do Cornelius / Ollama salvas com sucesso.');
    } catch (err) {
      setSettingsMsg(`Erro: ${err.message}`);
    } finally {
      setSavingSettings(false);
    }
  }

  async function handleLogout() {
    try {
      await api.logout();
    } catch {
      // even if already expired, clear local session
    } finally {
      clearSession();
      setUser(null);
      setCurrentAnalysis(null);
    }
  }

  async function handleLogoutAll() {
    try {
      await api.logoutAll();
    } catch {
      // ignore
    } finally {
      clearSession();
      setUser(null);
      setCurrentAnalysis(null);
    }
  }

  function handleCopyDiagnosis() {
    if (!currentAnalysis?.corneliusResponse) return;
    navigator.clipboard.writeText(currentAnalysis.corneliusResponse);
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  }

  if (!user) {
    return (
      <AuthScreen
        health={health}
        onAuthenticated={(loggedUser) => {
          setUser(loggedUser);
        }}
      />
    );
  }

  const details = currentAnalysis?.details;
  const possibleReasons = currentAnalysis?.possibleReasons?.length
    ? currentAnalysis.possibleReasons
    : DEFAULT_POSSIBLE_REASONS;
  const isOllamaOnline = settings ? settings.ollamaOnline : health?.ollamaOnline;
  const activeModel = settings?.ollamaModel || health?.ollamaModel || 'llama3.2:latest';

  return (
    <div className="app-frame">
      {/* Left Sidebar (matching ErrorCause mockup) */}
      <aside className="sidebar">
        <div className="sidebar-brand">
          <ErrorCauseMark size={30} />
          <div className="brand-text">
            <span className="brand-main">
              Error<span className="accent">Cause</span>
            </span>
            <span className="brand-sub">Detecção de erros</span>
          </div>
        </div>

        <nav className="sidebar-nav">
          <button
            type="button"
            className={`nav-item ${activeTab === 'analyze' ? 'active' : ''}`}
            onClick={() => setActiveTab('analyze')}
          >
            <Search size={18} />
            <span>Analisar erro</span>
          </button>

          <button
            type="button"
            className={`nav-item ${activeTab === 'history' ? 'active' : ''}`}
            onClick={() => {
              setActiveTab('history');
              loadHistory();
            }}
          >
            <Clock size={18} />
            <span>Histórico</span>
            {history.length > 0 && <span className="nav-count">{history.length}</span>}
          </button>

          <button
            type="button"
            className={`nav-item ${activeTab === 'kb' ? 'active' : ''}`}
            onClick={() => {
              setActiveTab('kb');
              loadKnowledgeBase();
            }}
          >
            <Database size={18} />
            <span>Base de Erros</span>
            {kbEntries.length > 0 && <span className="nav-count">{kbEntries.length}</span>}
          </button>

          <button
            type="button"
            className={`nav-item ${activeTab === 'settings' ? 'active' : ''}`}
            onClick={() => {
              setActiveTab('settings');
              loadSettings();
            }}
          >
            <Settings size={18} />
            <span>Configurações</span>
          </button>
        </nav>

        <div className="sidebar-footer">
          <div className="cornelius-sidebar-card">
            <div className="cornelius-sidebar-title">
              <span className={`status-dot ${isOllamaOnline ? 'online' : 'warn'}`} />
              <span>Cornelius Operando</span>
            </div>
            <div className="cornelius-sidebar-meta">
              Motor: <strong>Ollama Local</strong>
            </div>
            <div className="cornelius-sidebar-model" title={activeModel}>
              {activeModel}
            </div>
          </div>

          <div className="user-bar">
            <div className="user-avatar">{(user.name || 'U').charAt(0).toUpperCase()}</div>
            <div className="user-meta">
              <strong title={user.name}>{user.name}</strong>
              <span title={user.email}>{user.email}</span>
            </div>
            <button
              type="button"
              className="icon-btn-dark"
              title="Sair (revogar JWT/JTI)"
              onClick={handleLogout}
            >
              <LogOut size={16} />
            </button>
          </div>
        </div>
      </aside>

      {/* Main Content Area */}
      <main className="main-workspace">
        {/* Top bar */}
        <header className="workspace-header">
          <div>
            <h1 className="page-title">
              {activeTab === 'analyze' && 'Analisar erro'}
              {activeTab === 'history' && 'Histórico de análises'}
              {activeTab === 'kb' && 'Base de Erros Local'}
              {activeTab === 'settings' && 'Configurações'}
            </h1>
          </div>

          <div className="cornelius-pill light">
            <span className={`status-dot ${isOllamaOnline ? 'online' : 'warn'}`} />
            <Cpu size={14} />
            <span>
              <strong>Cornelius AI</strong> operando via Ollama Local ({activeModel})
            </span>
          </div>
        </header>

        {/* TAB 1: ANALISAR ERRO */}
        {activeTab === 'analyze' && (
          <div className="analyze-grid">
            {/* Left primary column */}
            <section className="analyze-left">
              {/* Paste Error Input Card */}
              <form className="card input-card" onSubmit={handleAnalyze}>
                <div className="input-card-header">
                  <div className="input-title-row">
                    <Terminal size={17} className="accent-icon" />
                    <span>Cole a mensagem de erro ou stack trace</span>
                  </div>
                  <div className="sample-pills">
                    {SAMPLE_ERRORS.map((sample) => (
                      <button
                        key={sample.label}
                        type="button"
                        className="sample-pill"
                        onClick={() => {
                          setErrorText(sample.text);
                          setEnvironmentStack(sample.stack);
                          setAnalyzeError('');
                        }}
                      >
                        {sample.label}
                      </button>
                    ))}
                  </div>
                </div>

                <div className="stack-row">
                  <label htmlFor="env-stack">Ambiente / Stack (opcional):</label>
                  <input
                    id="env-stack"
                    type="text"
                    value={environmentStack}
                    onChange={(e) => setEnvironmentStack(e.target.value)}
                    placeholder="Ex.: Java 22, Spring Boot 3, PostgreSQL, React..."
                  />
                </div>

                <textarea
                  className="error-textarea"
                  rows={6}
                  placeholder="Cole aqui o erro, exceção, stack trace ou log do terminal..."
                  value={errorText}
                  onChange={(e) => setErrorText(e.target.value)}
                />

                {analyzeError && (
                  <div className="alert-error">
                    <AlertCircle size={16} />
                    <span>{analyzeError}</span>
                  </div>
                )}

                <div className="input-actions">
                  <span className="cornelius-note">
                    <Sparkles size={14} />
                    <span>
                      Diagnóstico conduzido pelo <strong>Cornelius</strong> cruzando a base de erros
                      local
                    </span>
                  </span>
                  <div className="btn-group">
                    {currentAnalysis && (
                      <button
                        type="button"
                        className="btn-secondary"
                        onClick={() => {
                          setCurrentAnalysis(null);
                          setErrorText('');
                        }}
                      >
                        Limpar
                      </button>
                    )}
                    <button type="submit" className="btn-primary" disabled={analyzing}>
                      {analyzing ? (
                        <>
                          <Loader2 size={16} className="spin" />
                          <span>Cornelius analisando...</span>
                        </>
                      ) : (
                        <>
                          <Search size={16} />
                          <span>Analisar com Cornelius</span>
                        </>
                      )}
                    </button>
                  </div>
                </div>
              </form>

              {/* Result OR Waiting Card (matching mockup!) */}
              {!currentAnalysis && !analyzing && (
                <div className="card waiting-card">
                  <WaitingDocumentIllustration />
                  <h2>Aguardando análise</h2>
                  <p>Envie seu log ou descreva o erro para começar a análise.</p>
                  <div className="waiting-badge">
                    Operado por <strong>Cornelius AI</strong> • Motor local Ollama
                  </div>
                </div>
              )}

              {analyzing && (
                <div className="card waiting-card loading-state">
                  <Loader2 size={46} className="spin accent-icon" />
                  <h2>Cornelius está analisando o erro...</h2>
                  <p>
                    Consultando registros similares na base de erros local e gerando o passo a passo
                    de depuração via Ollama ({activeModel}).
                  </p>
                </div>
              )}

              {currentAnalysis && !analyzing && (
                <div className="card result-card">
                  <div className="result-header">
                    <div className="result-title-group">
                      <span className="cornelius-tag">
                        <Cpu size={14} />
                        <span>{currentAnalysis.engineLabel || 'Cornelius AI (via Ollama Local)'}</span>
                      </span>
                      <span className={`kb-badge ${currentAnalysis.matchedFromKb ? 'hit' : 'miss'}`}>
                        <BookOpen size={13} />
                        <span>
                          {currentAnalysis.matchedFromKb
                            ? 'Correspondência na Base de Erros Local'
                            : 'Análise Geral (sem match direto na base)'}
                        </span>
                      </span>
                    </div>

                    <button
                      type="button"
                      className="btn-ghost"
                      onClick={handleCopyDiagnosis}
                      title="Copiar explicação do Cornelius"
                    >
                      {copied ? <Check size={15} /> : <Copy size={15} />}
                      <span>{copied ? 'Copiado' : 'Copiar'}</span>
                    </button>
                  </div>

                  {currentAnalysis.matchedKbSummary && (
                    <div className="matched-kb-banner">
                      <strong>Registros cruzados da base local:</strong>{' '}
                      {currentAnalysis.matchedKbSummary}
                    </div>
                  )}

                  <div className="raw-error-preview">
                    <div className="raw-error-label">Erro recebido</div>
                    <pre>{currentAnalysis.rawError}</pre>
                  </div>

                  <div className="diagnosis-body">
                    <CorneliusResponseView text={currentAnalysis.corneliusResponse} />
                  </div>
                </div>
              )}
            </section>

            {/* Right Sidebar Cards (exact match to mockup: Detalhes do erro + Possíveis motivos) */}
            <aside className="analyze-right">
              <div className="card details-card">
                <h3>Detalhes do erro</h3>
                <dl className="details-list">
                  <div className="detail-row">
                    <dt>Tipo:</dt>
                    <dd className={details?.type ? 'val-strong' : 'val-empty'}>
                      {details?.type || '—'}
                    </dd>
                  </div>
                  <div className="detail-row">
                    <dt>Mensagem:</dt>
                    <dd className={details?.message ? 'val-msg' : 'val-empty'}>
                      {details?.message || '—'}
                    </dd>
                  </div>
                  <div className="detail-row">
                    <dt>Arquivo:</dt>
                    <dd className="val-mono">{details?.file || '—'}</dd>
                  </div>
                  <div className="detail-row">
                    <dt>Linha:</dt>
                    <dd className="val-mono">{details?.line || '—'}</dd>
                  </div>
                  <div className="detail-row">
                    <dt>Código:</dt>
                    <dd className="val-code">{details?.code || '—'}</dd>
                  </div>
                </dl>
              </div>

              <div className="card reasons-card">
                <h3>Possíveis motivos</h3>
                <ul className="reasons-list">
                  {possibleReasons.map((reason, idx) => (
                    <li
                      key={`${reason}-${idx}`}
                      className={currentAnalysis ? 'reason-detected' : 'reason-default'}
                    >
                      <span className="reason-dot" />
                      <span>{reason}</span>
                    </li>
                  ))}
                </ul>
              </div>
            </aside>
          </div>
        )}

        {/* TAB 2: HISTÓRICO */}
        {activeTab === 'history' && (
          <div className="section-stack">
            <div className="section-toolbar">
              <p className="muted">
                Todas as análises salvas no PostgreSQL para sua conta (autenticadas com JWT + JTI).
              </p>
              <button type="button" className="btn-secondary" onClick={loadHistory}>
                <RefreshCw size={15} />
                <span>Atualizar</span>
              </button>
            </div>

            {loadingHistory ? (
              <div className="card waiting-card">
                <Loader2 size={32} className="spin accent-icon" />
                <p>Carregando histórico...</p>
              </div>
            ) : history.length === 0 ? (
              <div className="card waiting-card">
                <Clock size={42} className="muted-icon" />
                <h2>Nenhuma análise registrada ainda</h2>
                <p>Volte para "Analisar erro" e cole seu primeiro erro para o Cornelius.</p>
              </div>
            ) : (
              <div className="history-list">
                {history.map((item) => (
                  <div key={item.id} className="card history-item">
                    <div className="history-item-main">
                      <div className="history-item-top">
                        <span className="error-type-chip">{item.details?.type || 'Erro'}</span>
                        {item.environmentStack && (
                          <span className="stack-chip">{item.environmentStack}</span>
                        )}
                        <span className="history-date">
                          {new Date(item.createdAt).toLocaleString('pt-BR')}
                        </span>
                      </div>
                      <p className="history-msg">{item.details?.message || item.rawError}</p>
                      <div className="history-meta">
                        <span>Motor: {item.engineLabel || 'Cornelius AI'}</span>
                        <span>• Modelo: {item.modelUsed || activeModel}</span>
                        {item.matchedFromKb && <span className="kb-mini-hit">• Base local</span>}
                      </div>
                    </div>

                    <div className="history-actions">
                      <button
                        type="button"
                        className="btn-primary small"
                        onClick={() => {
                          setCurrentAnalysis(item);
                          setErrorText(item.rawError || '');
                          setEnvironmentStack(item.environmentStack || '');
                          setActiveTab('analyze');
                        }}
                      >
                        Abrir
                      </button>
                      <button
                        type="button"
                        className="btn-danger-ghost"
                        title="Excluir análise"
                        onClick={() => handleDeleteHistory(item.id)}
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {/* TAB 3: BASE DE ERROS LOCAL */}
        {activeTab === 'kb' && (
          <div className="section-stack">
            <div className="section-toolbar">
              <p className="muted">
                O <strong>Cornelius</strong> consulta prioritariamente estes registros no PostgreSQL
                antes de responder.
              </p>
              <button
                type="button"
                className="btn-primary"
                onClick={() => setShowKbForm((v) => !v)}
              >
                <Plus size={16} />
                <span>{showKbForm ? 'Cancelar' : 'Novo registro na base'}</span>
              </button>
            </div>

            {showKbForm && (
              <form className="card kb-form" onSubmit={handleCreateKb}>
                <h3>Cadastrar padrão conhecido de erro</h3>
                <div className="form-grid-2">
                  <label className="field">
                    <span>Título *</span>
                    <input
                      required
                      value={kbForm.title}
                      onChange={(e) => setKbForm({ ...kbForm, title: e.target.value })}
                      placeholder="Ex.: Erro de token JWT expirado"
                    />
                  </label>
                  <label className="field">
                    <span>Tipo do erro *</span>
                    <input
                      required
                      value={kbForm.errorType}
                      onChange={(e) => setKbForm({ ...kbForm, errorType: e.target.value })}
                      placeholder="Ex.: ExpiredJwtException"
                    />
                  </label>
                  <label className="field">
                    <span>Código (opcional)</span>
                    <input
                      value={kbForm.errorCode}
                      onChange={(e) => setKbForm({ ...kbForm, errorCode: e.target.value })}
                      placeholder="Ex.: 401, 23505, ECONNREFUSED"
                    />
                  </label>
                  <label className="field">
                    <span>Stack / Tecnologia *</span>
                    <input
                      required
                      value={kbForm.stackTag}
                      onChange={(e) => setKbForm({ ...kbForm, stackTag: e.target.value })}
                      placeholder="Ex.: Java / Spring Boot"
                    />
                  </label>
                </div>

                <label className="field">
                  <span>Palavras-chave (separadas por vírgula) *</span>
                  <input
                    required
                    value={kbForm.keywords}
                    onChange={(e) => setKbForm({ ...kbForm, keywords: e.target.value })}
                    placeholder="expired, jwt, bearer, unauthorized, 401"
                  />
                </label>

                <label className="field">
                  <span>Causa conhecida *</span>
                  <textarea
                    required
                    rows={2}
                    value={kbForm.rootCause}
                    onChange={(e) => setKbForm({ ...kbForm, rootCause: e.target.value })}
                  />
                </label>

                <label className="field">
                  <span>Passos de debug e correção *</span>
                  <textarea
                    required
                    rows={3}
                    value={kbForm.debugSteps}
                    onChange={(e) => setKbForm({ ...kbForm, debugSteps: e.target.value })}
                  />
                </label>

                <label className="field">
                  <span>O que verificar se persistir *</span>
                  <textarea
                    required
                    rows={2}
                    value={kbForm.verificationChecks}
                    onChange={(e) => setKbForm({ ...kbForm, verificationChecks: e.target.value })}
                  />
                </label>

                <div className="form-actions">
                  <button type="submit" className="btn-primary" disabled={savingKb}>
                    {savingKb ? 'Salvando...' : 'Salvar na Base de Erros'}
                  </button>
                </div>
              </form>
            )}

            {loadingKb ? (
              <div className="card waiting-card">
                <Loader2 size={32} className="spin accent-icon" />
                <p>Carregando base de erros...</p>
              </div>
            ) : (
              <div className="kb-grid">
                {kbEntries.map((entry) => (
                  <div key={entry.id} className="card kb-card">
                    <div className="kb-card-top">
                      <div>
                        <span className="error-type-chip">{entry.errorType}</span>
                        <span className="stack-chip">{entry.stackTag}</span>
                        {entry.errorCode && <span className="code-chip">{entry.errorCode}</span>}
                      </div>
                      <button
                        type="button"
                        className="btn-danger-ghost"
                        title="Remover da base"
                        onClick={() => handleDeleteKb(entry.id)}
                      >
                        <Trash2 size={15} />
                      </button>
                    </div>
                    <h4>{entry.title}</h4>
                    <p className="kb-cause">{entry.rootCause}</p>
                    <div className="kb-keywords">
                      <strong>Keywords:</strong> {entry.keywords}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {/* TAB 4: CONFIGURAÇÕES */}
        {activeTab === 'settings' && (
          <div className="settings-grid">
            <form className="card settings-card" onSubmit={handleSaveSettings}>
              <div className="settings-head">
                <Cpu size={20} className="accent-icon" />
                <div>
                  <h3>Motor Cornelius (Ollama Local)</h3>
                  <p className="muted">
                    Configure o servidor Ollama local operado pelo Cornelius até a integração com o
                    site principal.
                  </p>
                </div>
              </div>

              <div className={`status-banner ${settings?.ollamaOnline ? 'ok' : 'warn'}`}>
                {settings?.ollamaOnline ? <CheckCircle2 size={17} /> : <AlertCircle size={17} />}
                <span>
                  {settings?.statusMessage || 'Verificando status do Ollama local...'}
                </span>
              </div>

              <label className="field">
                <span>URL do Ollama Local</span>
                <input
                  required
                  value={settingsForm.ollamaBaseUrl}
                  onChange={(e) =>
                    setSettingsForm({ ...settingsForm, ollamaBaseUrl: e.target.value })
                  }
                  placeholder="http://localhost:11434"
                />
              </label>

              <label className="field">
                <span>Modelo Ollama (usado pelo Cornelius)</span>
                {settings?.availableModels?.length > 0 ? (
                  <select
                    value={settingsForm.ollamaModel}
                    onChange={(e) =>
                      setSettingsForm({ ...settingsForm, ollamaModel: e.target.value })
                    }
                  >
                    {settings.availableModels.map((m) => (
                      <option key={m} value={m}>
                        {m}
                      </option>
                    ))}
                    {!settings.availableModels.includes(settingsForm.ollamaModel) && (
                      <option value={settingsForm.ollamaModel}>{settingsForm.ollamaModel}</option>
                    )}
                  </select>
                ) : (
                  <input
                    required
                    value={settingsForm.ollamaModel}
                    onChange={(e) =>
                      setSettingsForm({ ...settingsForm, ollamaModel: e.target.value })
                    }
                    placeholder="llama3.2:latest"
                  />
                )}
              </label>

              <label className="field">
                <span>Stack / Ambiente padrão</span>
                <input
                  value={settingsForm.defaultStack}
                  onChange={(e) =>
                    setSettingsForm({ ...settingsForm, defaultStack: e.target.value })
                  }
                  placeholder="Java / Spring Boot / React / PostgreSQL"
                />
              </label>

              {settingsMsg && <div className="settings-feedback">{settingsMsg}</div>}

              <div className="form-actions">
                <button type="button" className="btn-secondary" onClick={loadSettings}>
                  <RefreshCw size={15} />
                  <span>Testar conexão</span>
                </button>
                <button type="submit" className="btn-primary" disabled={savingSettings}>
                  {savingSettings ? 'Salvando...' : 'Salvar configurações'}
                </button>
              </div>
            </form>

            <div className="card settings-card">
              <div className="settings-head">
                <Shield size={20} className="accent-icon" />
                <div>
                  <h3>Segurança JWT &amp; JTI (Spring Security)</h3>
                  <p className="muted">
                    Sessões ativas rastreadas por JTI no PostgreSQL. Revogue a qualquer momento.
                  </p>
                </div>
              </div>

              <div className="sessions-list">
                {sessions.map((s) => (
                  <div key={s.jti} className="session-item">
                    <div>
                      <div className="session-top">
                        <span className="stack-chip">{s.clientType}</span>
                        {s.current && <span className="kb-mini-hit">Sessão atual</span>}
                      </div>
                      <div className="session-jti">JTI: {s.jti}</div>
                      <div className="session-exp">
                        Expira em: {new Date(s.expiresAt).toLocaleString('pt-BR')}
                      </div>
                    </div>
                  </div>
                ))}
              </div>

              <div className="form-actions">
                <button type="button" className="btn-danger" onClick={handleLogoutAll}>
                  <LogOut size={15} />
                  <span>Revogar todas as sessões (JTIs)</span>
                </button>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}

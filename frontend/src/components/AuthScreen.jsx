import React, { useState } from 'react';
import { ShieldCheck, Cpu, ArrowRight, Loader2, AlertCircle } from 'lucide-react';
import { api, saveSession } from '../api';
import { ErrorCauseMark } from './ErrorCauseLogo';

export default function AuthScreen({ onAuthenticated, health }) {
  const [mode, setMode] = useState('login');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res =
        mode === 'login'
          ? await api.login({ email, password })
          : await api.register({ name, email, password });
      saveSession(res);
      onAuthenticated(res.user);
    } catch (err) {
      setError(err.message || 'Falha na autenticação.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-shell">
      <div className="auth-hero">
        <div className="auth-hero-top">
          <div className="brand-lockup light">
            <ErrorCauseMark size={48} />
            <div>
              <div className="brand-title-lg">
                <span>Error</span>
                <span className="accent">Cause</span>
              </div>
              <div className="brand-subtitle">Detecção e depuração inteligente de erros</div>
            </div>
          </div>
        </div>

        <div className="auth-hero-body">
          <div className="cornelius-pill dark">
            <span className={`status-dot ${health?.ollamaOnline ? 'online' : 'warn'}`} />
            <Cpu size={14} />
            <span>Operado por Cornelius AI • Motor Ollama Local</span>
          </div>
          <h1>Cole seu erro ou stack trace e descubra como debugar em segundos.</h1>
          <p>
            O <strong>Cornelius</strong> cruza seu erro com a base de erros local no PostgreSQL e
            gera um roteiro objetivo de causa provável, depuração passo a passo e verificações
            rápidas.
          </p>

          <div className="auth-feature-grid">
            <div className="auth-feature">
              <ShieldCheck size={18} />
              <div>
                <strong>Spring Security + JWT &amp; JTI</strong>
                <span>Sessões rastreadas por JTI com revogação imediata no logout.</span>
              </div>
            </div>
            <div className="auth-feature">
              <Cpu size={18} />
              <div>
                <strong>Cornelius via Ollama Local</strong>
                <span>
                  {health?.ollamaOnline
                    ? `Online (${health.ollamaModel || 'llama3.2:latest'}) — pronto para integração.`
                    : 'Pronto para operar localmente com seu modelo Ollama.'}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="auth-panel">
        <div className="auth-card">
          <div className="auth-tabs">
            <button
              type="button"
              className={mode === 'login' ? 'active' : ''}
              onClick={() => {
                setMode('login');
                setError('');
              }}
            >
              Entrar
            </button>
            <button
              type="button"
              className={mode === 'register' ? 'active' : ''}
              onClick={() => {
                setMode('register');
                setError('');
              }}
            >
              Criar conta
            </button>
          </div>

          <h2>{mode === 'login' ? 'Acesse sua conta' : 'Crie sua conta ErrorCause'}</h2>
          <p className="muted">
            {mode === 'login'
              ? 'Use a mesma conta no site React e no aplicativo desktop JavaFX.'
              : 'Seus diagnósticos, configurações do Cornelius e histórico ficam salvos no PostgreSQL.'}
          </p>

          {error && (
            <div className="alert-error">
              <AlertCircle size={16} />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="auth-form">
            {mode === 'register' && (
              <label className="field">
                <span>Nome</span>
                <input
                  type="text"
                  required
                  minLength={2}
                  placeholder="Seu nome"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                />
              </label>
            )}

            <label className="field">
              <span>E-mail</span>
              <input
                type="email"
                required
                placeholder="voce@exemplo.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </label>

            <label className="field">
              <span>Senha</span>
              <input
                type="password"
                required
                minLength={6}
                placeholder="Mínimo de 6 caracteres"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </label>

            <button type="submit" className="btn-primary full" disabled={loading}>
              {loading ? (
                <>
                  <Loader2 size={17} className="spin" />
                  <span>Autenticando...</span>
                </>
              ) : (
                <>
                  <span>{mode === 'login' ? 'Entrar no ErrorCause' : 'Criar conta e entrar'}</span>
                  <ArrowRight size={17} />
                </>
              )}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}

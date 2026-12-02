import React from 'react';

function renderInlineFormatting(text) {
  const parts = text.split(/(\*\*[^*]+\*\*|`[^`]+`)/g);
  return parts.map((part, idx) => {
    if (part.startsWith('**') && part.endsWith('**')) {
      return <strong key={idx}>{part.slice(2, -2)}</strong>;
    }
    if (part.startsWith('`') && part.endsWith('`')) {
      return (
        <code key={idx} className="inline-code">
          {part.slice(1, -1)}
        </code>
      );
    }
    return <React.Fragment key={idx}>{part}</React.Fragment>;
  });
}

export default function CorneliusResponseView({ text }) {
  if (!text) return null;

  const lines = text.replace(/\r\n/g, '\n').split('\n');
  const blocks = [];
  let inCodeBlock = false;
  let codeLines = [];

  lines.forEach((rawLine, idx) => {
    const trimmed = rawLine.trim();

    if (trimmed.startsWith('```')) {
      if (inCodeBlock) {
        blocks.push(
          <pre key={`code-${idx}`} className="md-code-block">
            <code>{codeLines.join('\n')}</code>
          </pre>
        );
        codeLines = [];
        inCodeBlock = false;
      } else {
        inCodeBlock = true;
      }
      return;
    }

    if (inCodeBlock) {
      codeLines.push(rawLine);
      return;
    }

    if (!trimmed) {
      blocks.push(<div key={`sp-${idx}`} className="md-spacer" />);
      return;
    }

    const sectionMatch = trimmed.match(
      /^[-*]?\s*\*\*(Resumo do erro|Causa provável|Como debugar e resolver|O que verificar se persistir):?\*\*\s*(.*)$/i
    );
    if (sectionMatch) {
      blocks.push(
        <div key={`sec-${idx}`} className="cornelius-section-head">
          <span className="cornelius-section-badge">{sectionMatch[1]}</span>
          {sectionMatch[2] && (
            <p className="cornelius-section-inline">{renderInlineFormatting(sectionMatch[2])}</p>
          )}
        </div>
      );
      return;
    }

    if (/^\d+\.\s+/.test(trimmed)) {
      blocks.push(
        <div key={`ol-${idx}`} className="md-list-item numbered">
          {renderInlineFormatting(trimmed)}
        </div>
      );
      return;
    }

    if (/^[-*•]\s+/.test(trimmed)) {
      blocks.push(
        <div key={`ul-${idx}`} className="md-list-item bullet">
          <span className="bullet-dot" />
          <span>{renderInlineFormatting(trimmed.replace(/^[-*•]\s+/, ''))}</span>
        </div>
      );
      return;
    }

    blocks.push(
      <p key={`p-${idx}`} className="md-paragraph">
        {renderInlineFormatting(trimmed)}
      </p>
    );
  });

  if (inCodeBlock && codeLines.length > 0) {
    blocks.push(
      <pre key="code-final" className="md-code-block">
        <code>{codeLines.join('\n')}</code>
      </pre>
    );
  }

  return <div className="cornelius-markdown">{blocks}</div>;
}

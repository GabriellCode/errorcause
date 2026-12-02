import React from 'react';

export function ErrorCauseMark({ size = 34 }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 64 64"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      aria-hidden="true"
    >
      <circle cx="27" cy="27" r="19" stroke="#22C55E" strokeWidth="5.5" fill="rgba(34,197,94,0.12)" />
      <path
        d="M21.5 22L16.5 27L21.5 32"
        stroke="#22C55E"
        strokeWidth="3.2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <path
        d="M32.5 22L37.5 27L32.5 32"
        stroke="#22C55E"
        strokeWidth="3.2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <path
        d="M29 20.5L25 33.5"
        stroke="#22C55E"
        strokeWidth="3"
        strokeLinecap="round"
      />
      <path
        d="M41.5 41.5L55 55"
        stroke="#16A34A"
        strokeWidth="7"
        strokeLinecap="round"
      />
    </svg>
  );
}

export function WaitingDocumentIllustration() {
  return (
    <svg
      width="112"
      height="112"
      viewBox="0 0 120 120"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      aria-hidden="true"
    >
      <path
        d="M28 18C28 14.6863 30.6863 12 34 12H70L92 34V94C92 97.3137 89.3137 100 86 100H34C30.6863 100 28 97.3137 28 94V18Z"
        fill="#FFFFFF"
        stroke="#1E293B"
        strokeWidth="3.2"
        strokeLinejoin="round"
      />
      <path
        d="M70 12V28C70 31.3137 72.6863 34 76 34H92"
        stroke="#1E293B"
        strokeWidth="3.2"
        strokeLinejoin="round"
      />
      <path
        d="M49 48L41 56L49 64"
        stroke="#16A34A"
        strokeWidth="3.6"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <path
        d="M71 48L79 56L71 64"
        stroke="#16A34A"
        strokeWidth="3.6"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <path
        d="M63 45L57 67"
        stroke="#16A34A"
        strokeWidth="3.4"
        strokeLinecap="round"
      />
      <circle cx="85" cy="83" r="16" fill="#FFFFFF" stroke="#22C55E" strokeWidth="5.5" />
      <path d="M97 95L108 106" stroke="#16A34A" strokeWidth="6.5" strokeLinecap="round" />
    </svg>
  );
}

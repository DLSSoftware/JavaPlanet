import { useCallback, useEffect, useRef, useState } from 'react';

const SpeechRecognition =
  typeof window !== 'undefined' ? window.SpeechRecognition || window.webkitSpeechRecognition : null;

export const voiceInputSupported = !!SpeechRecognition;
export const voiceOutputSupported = typeof window !== 'undefined' && 'speechSynthesis' in window;

/** Speech to text using the browser Web Speech API. */
export function useSpeechInput({ onInterim, onFinal }) {
  const [listening, setListening] = useState(false);
  const recRef = useRef(null);

  const start = useCallback(() => {
    if (!SpeechRecognition || recRef.current) return;
    const rec = new SpeechRecognition();
    rec.lang = 'en-US';
    rec.interimResults = true;
    rec.continuous = false;

    rec.onresult = (e) => {
      let text = '';
      for (let i = 0; i < e.results.length; i++) text += e.results[i][0].transcript;
      if (e.results[e.results.length - 1].isFinal) onFinal(text);
      else onInterim(text);
    };
    rec.onend = () => {
      recRef.current = null;
      setListening(false);
    };
    rec.onerror = () => {
      recRef.current = null;
      setListening(false);
    };

    recRef.current = rec;
    setListening(true);
    rec.start();
  }, [onInterim, onFinal]);

  const stop = useCallback(() => recRef.current && recRef.current.stop(), []);

  useEffect(() => () => recRef.current && recRef.current.abort(), []);

  return { listening, start, stop };
}

/**
 * Text to speech that speaks the reply sentence by sentence while it is still streaming.
 */
export function createSpeaker() {
  let pending = '';

  function say(text) {
    const clean = text.replace(/[*_`#>]/g, '').trim();
    if (!clean || !voiceOutputSupported) return;
    window.speechSynthesis.speak(new SpeechSynthesisUtterance(clean));
  }

  return {
    push(token) {
      pending += token;
      const m = pending.match(/^[\s\S]*?[.!?\n](\s|$)/);
      if (m) {
        say(m[0]);
        pending = pending.slice(m[0].length);
      }
    },
    flush() {
      say(pending);
      pending = '';
    },
    cancel() {
      pending = '';
      if (voiceOutputSupported) window.speechSynthesis.cancel();
    }
  };
}

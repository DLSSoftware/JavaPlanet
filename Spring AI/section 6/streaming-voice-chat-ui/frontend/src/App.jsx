import { useCallback, useEffect, useRef, useState } from 'react';
import { streamChat } from './api.js';
import {
  createSpeaker,
  useSpeechInput,
  voiceInputSupported,
  voiceOutputSupported
} from './hooks/useVoice.js';

export default function App() {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [streaming, setStreaming] = useState(false);
  const [speakReplies, setSpeakReplies] = useState(false);
  const [error, setError] = useState('');

  const abortRef = useRef(null);
  const speakerRef = useRef(createSpeaker());
  const bottomRef = useRef(null);
  const speakRef = useRef(speakReplies);
  speakRef.current = speakReplies;

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const send = useCallback(
    async (text) => {
      const content = text.trim();
      if (!content || streaming) return;

      setError('');
      setInput('');
      speakerRef.current.cancel();

      const history = [...messages, { role: 'user', content }];
      setMessages([...history, { role: 'assistant', content: '' }]);
      setStreaming(true);

      const controller = new AbortController();
      abortRef.current = controller;

      try {
        await streamChat(history, {
          signal: controller.signal,
          onToken: (token) => {
            setMessages((prev) => {
              const copy = [...prev];
              const last = copy[copy.length - 1];
              copy[copy.length - 1] = { ...last, content: last.content + token };
              return copy;
            });
            if (speakRef.current) speakerRef.current.push(token);
          }
        });
        if (speakRef.current) speakerRef.current.flush();
      } catch (e) {
        if (e.name !== 'AbortError') setError(e.message);
      } finally {
        setStreaming(false);
        abortRef.current = null;
      }
    },
    [messages, streaming]
  );

  const stop = () => {
    abortRef.current?.abort();
    speakerRef.current.cancel();
  };

  const clear = () => {
    stop();
    setMessages([]);
    setError('');
  };

  // voice input: show words while talking, send when the sentence is final
  const mic = useSpeechInput({
    onInterim: setInput,
    onFinal: (text) => {
      setInput(text);
      send(text);
    }
  });

  return (
    <div className="app">
      <header>
        <h1>Streaming &amp; Voice Chat</h1>
        <div className="tools">
          {voiceOutputSupported && (
            <label className="toggle">
              <input
                type="checkbox"
                checked={speakReplies}
                onChange={(e) => {
                  setSpeakReplies(e.target.checked);
                  if (!e.target.checked) speakerRef.current.cancel();
                }}
              />
              Speak replies
            </label>
          )}
          <button className="ghost" onClick={clear}>New chat</button>
        </div>
      </header>

      <main className="chat">
        {messages.length === 0 && (
          <div className="empty">Ask anything by typing or tap the mic and speak.</div>
        )}
        {messages.map((m, i) => (
          <div key={i} className={'row ' + m.role}>
            <div className="bubble">
              {m.content}
              {streaming && i === messages.length - 1 && m.role === 'assistant' && (
                <span className="cursor" />
              )}
            </div>
          </div>
        ))}
        {error && <div className="error">{error}</div>}
        <div ref={bottomRef} />
      </main>

      <form
        className="composer"
        onSubmit={(e) => {
          e.preventDefault();
          send(input);
        }}
      >
        {voiceInputSupported && (
          <button
            type="button"
            className={'mic' + (mic.listening ? ' on' : '')}
            onClick={mic.listening ? mic.stop : mic.start}
            title="Voice input"
          >
            {mic.listening ? '■' : '🎤'}
          </button>
        )}
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder={mic.listening ? 'Listening...' : 'Type your message'}
          disabled={streaming}
        />
        {streaming ? (
          <button type="button" className="stop" onClick={stop}>Stop</button>
        ) : (
          <button type="submit" disabled={!input.trim()}>Send</button>
        )}
      </form>
    </div>
  );
}

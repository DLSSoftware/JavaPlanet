// Sends the conversation with POST and reads the Server-Sent Events from the response body.
// (The browser EventSource only supports GET, so fetch + ReadableStream is used.)
export async function streamChat(messages, { onToken, signal }) {
  const res = await fetch('/api/chat/stream', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ messages }),
    signal
  });
  if (!res.ok || !res.body) {
    throw new Error('Server error: ' + res.status);
  }

  const reader = res.body.getReader();
  const decoder = new TextDecoder();
  let buffer = '';

  while (true) {
    const { value, done } = await reader.read();
    if (done) break;
    buffer += decoder.decode(value, { stream: true });

    // a complete SSE event ends with a blank line
    let match;
    while ((match = buffer.match(/\r?\n\r?\n/))) {
      const raw = buffer.slice(0, match.index);
      buffer = buffer.slice(match.index + match[0].length);
      handleEvent(raw, onToken);
    }
  }
}

function handleEvent(raw, onToken) {
  let event = 'message';
  const dataLines = [];
  for (const line of raw.split(/\r?\n/)) {
    if (line.startsWith('event:')) event = line.slice(6).trim();
    else if (line.startsWith('data:')) dataLines.push(line.slice(5).trim());
  }
  if (!dataLines.length) return;
  const data = JSON.parse(dataLines.join('\n'));

  if (event === 'token') onToken(data.t);
  else if (event === 'error') throw new Error(data.message || 'Stream error');
}

(() => {
  const form = document.getElementById('chatForm');
  if (!form) return;
  const input = document.getElementById('messageInput');
  const messages = document.getElementById('chatMessages');
  const send = document.getElementById('sendButton');
  const suggestions = document.getElementById('suggestions');
  const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
  const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

  function addMessage(text, role) {
    const wrapper = document.createElement('div');
    wrapper.className = `message ${role}-message`;
    const bubble = document.createElement('div');
    bubble.className = 'bubble';
    bubble.textContent = text;
    wrapper.appendChild(bubble);
    messages.appendChild(wrapper);
    messages.scrollTop = messages.scrollHeight;
    return wrapper;
  }

  async function sendMessage(text) {
    const message = text.trim();
    if (!message || send.disabled) return;
    addMessage(message, 'user');
    input.value = '';
    input.style.height = 'auto';
    suggestions.hidden = true;
    send.disabled = true;
    const waiting = addMessage('Sedang menyiapkan jawaban...', 'assistant');
    try {
      const headers = { 'Content-Type': 'application/json' };
      if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;
      const response = await fetch('/petugas/ai/chat', {
        method: 'POST', headers, body: JSON.stringify({ message })
      });
      const data = await response.json();
      waiting.remove();
      if (!response.ok) throw new Error(data.detail || data.message || 'Terjadi kesalahan saat menghubungi AI.');
      addMessage(data.reply || 'Maaf, AI belum memberikan jawaban.', 'assistant');
    } catch (error) {
      waiting.remove();
      addMessage(error.message || 'Koneksi bermasalah. Silakan coba lagi.', 'assistant');
    } finally {
      send.disabled = false;
      input.focus();
    }
  }

  form.addEventListener('submit', event => { event.preventDefault(); sendMessage(input.value); });
  input.addEventListener('input', () => { input.style.height = 'auto'; input.style.height = `${Math.min(input.scrollHeight, 120)}px`; });
  input.addEventListener('keydown', event => { if (event.key === 'Enter' && !event.shiftKey) { event.preventDefault(); form.requestSubmit(); } });
  suggestions.addEventListener('click', event => {
    const button = event.target.closest('[data-prompt]');
    if (button) sendMessage(button.dataset.prompt);
  });
  if (window.lucide) window.lucide.createIcons();
})();

import React, { useEffect, useRef, useState } from 'react';
import { Bot, MessageCircle, Send, Sparkles, Trash2, UserRound, X } from 'lucide-react';
import { ApiResponse } from '../../../types/api';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';

type ChatMessage = {
  role: 'user' | 'assistant';
  content: string;
};

type AiChatResponse = {
  reply: string;
};

const suggestions = [
  'Giải thích một khái niệm khó theo cách dễ hiểu',
  'Hướng dẫn cách lập kế hoạch ôn tập trong một tuần',
  'Tạo ví dụ minh họa cho một chủ đề mình đang học',
];

export const AiChatWidget: React.FC = () => {
  const [open, setOpen] = useState(false);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const [error, setError] = useState('');
  const messagesRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (open && messagesRef.current) {
      messagesRef.current.scrollTo({
        top: messagesRef.current.scrollHeight,
        behavior: 'smooth',
      });
    }
  }, [messages, sending, open]);

  const sendMessage = async (text = input) => {
    const content = text.trim();
    if (!content || sending) return;

    const nextMessages: ChatMessage[] = [...messages, { role: 'user', content }];
    setMessages(nextMessages);
    setInput('');
    setError('');
    setSending(true);

    try {
      const response = await apiClient.post<ApiResponse<AiChatResponse>>('/ai/chat', {
        messages: nextMessages.slice(-12).map((message) => ({
          ...message,
          content: message.content.slice(0, 4000),
        })),
      }, {
        timeout: 100000,
      });
      setMessages((current) => [...current, { role: 'assistant', content: response.data.data.reply }]);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSending(false);
    }
  };

  const handleSubmit = (event: React.FormEvent) => {
    event.preventDefault();
    void sendMessage();
  };

  return (
    <div className="fixed bottom-4 right-4 z-50 flex flex-col items-end gap-3">
      {open && (
        <section
          id="ai-chat-panel"
          role="dialog"
          aria-labelledby="ai-chat-title"
          className="flex h-[560px] max-h-[calc(100dvh-6rem)] w-[calc(100vw-2rem)] flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-2xl sm:w-[380px]"
        >
          <header className="flex shrink-0 items-center justify-between border-b border-slate-200 px-4 py-3">
            <div className="flex items-center gap-3">
              <div className="rounded-xl bg-indigo-50 p-2 text-indigo-600">
                <Bot className="h-5 w-5" />
              </div>
              <div>
                <h2 id="ai-chat-title" className="font-semibold text-slate-900">Trợ lý học tập AI</h2>
                <p className="text-xs text-slate-500">Hỏi bài, giải thích, ôn tập</p>
              </div>
            </div>
            <div className="flex items-center">
              <button
                type="button"
                onClick={() => {
                  setMessages([]);
                  setError('');
                }}
                disabled={sending || messages.length === 0}
                className="rounded-lg p-2 text-slate-500 hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-40"
                aria-label="Xóa hội thoại"
                title="Xóa hội thoại"
              >
                <Trash2 className="h-4 w-4" />
              </button>
              <button
                type="button"
                onClick={() => setOpen(false)}
                className="rounded-lg p-2 text-slate-500 hover:bg-slate-100"
                aria-label="Đóng chat"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
          </header>

          <div ref={messagesRef} className="min-h-0 flex-1 space-y-4 overflow-y-auto p-4" aria-live="polite">
            {messages.length === 0 ? (
              <div className="flex min-h-full flex-col justify-center text-center">
                <div className="mb-3 self-center rounded-2xl bg-indigo-50 p-3 text-indigo-600">
                  <Bot className="h-7 w-7" />
                </div>
                <h3 className="font-semibold text-slate-900">Bạn muốn ôn tập điều gì?</h3>
                <p className="mt-2 text-xs leading-5 text-slate-500">
                  Hỏi về môn học, khái niệm hoặc bài tập. Hãy kiểm tra lại những kiến thức quan trọng.
                </p>
                <div className="mt-4 grid gap-2 text-left">
                  {suggestions.map((suggestion) => (
                    <button
                      key={suggestion}
                      type="button"
                      onClick={() => void sendMessage(suggestion)}
                      disabled={sending}
                      className="flex items-start gap-2 rounded-xl border border-slate-200 px-3 py-2.5 text-xs text-slate-700 hover:border-indigo-200 hover:bg-indigo-50 disabled:opacity-50"
                    >
                      <Sparkles className="mt-0.5 h-4 w-4 shrink-0 text-indigo-500" />
                      {suggestion}
                    </button>
                  ))}
                </div>
              </div>
            ) : (
              messages.map((message, index) => (
                <div
                  key={`${index}-${message.role}`}
                  className={`flex gap-2 ${message.role === 'user' ? 'justify-end' : 'justify-start'}`}
                >
                  {message.role === 'assistant' && (
                    <div className="mt-1 h-fit rounded-full bg-indigo-50 p-1.5 text-indigo-600">
                      <Bot className="h-4 w-4" />
                    </div>
                  )}
                  <div
                    className={`max-w-[85%] whitespace-pre-wrap rounded-2xl px-3 py-2.5 text-sm leading-5 ${
                      message.role === 'user'
                        ? 'rounded-br-md bg-indigo-600 text-white'
                        : 'rounded-bl-md bg-slate-100 text-slate-800'
                    }`}
                  >
                    {message.content}
                  </div>
                  {message.role === 'user' && (
                    <div className="mt-1 h-fit rounded-full bg-slate-100 p-1.5 text-slate-600">
                      <UserRound className="h-4 w-4" />
                    </div>
                  )}
                </div>
              ))
            )}

            {sending && (
              <div className="flex items-center gap-2 text-sm text-slate-500">
                <div className="rounded-full bg-indigo-50 p-1.5 text-indigo-600">
                  <Bot className="h-4 w-4" />
                </div>
                AI đang trả lời...
              </div>
            )}
            {error && (
              <div role="alert" className="rounded-lg border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-700">
                {error}
              </div>
            )}
          </div>

          <form onSubmit={handleSubmit} className="shrink-0 border-t border-slate-200 p-3">
            <div className="flex items-end gap-2 rounded-2xl border border-slate-300 bg-white p-2 focus-within:border-indigo-400 focus-within:ring-2 focus-within:ring-indigo-100">
              <textarea
                value={input}
                onChange={(event) => setInput(event.target.value)}
                onKeyDown={(event) => {
                  if (event.key === 'Enter' && !event.shiftKey) {
                    event.preventDefault();
                    void sendMessage();
                  }
                }}
                maxLength={1000}
                rows={2}
                placeholder="Nhập câu hỏi..."
                aria-label="Tin nhắn gửi cho AI"
                className="max-h-28 min-h-10 flex-1 resize-y border-0 bg-transparent px-2 py-2 text-sm text-slate-800 outline-none placeholder:text-slate-400 focus:ring-0"
              />
              <button
                type="submit"
                disabled={sending || !input.trim()}
                className="inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-indigo-600 text-white hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-50"
                aria-label="Gửi tin nhắn"
              >
                <Send className="h-4 w-4" />
              </button>
            </div>
            <div className="mt-1.5 flex items-center justify-between text-[11px] text-slate-400">
              <span>Hội thoại chỉ lưu trong phiên hiện tại.</span>
              <span className={input.length >= 900 ? 'text-amber-600' : ''}>{input.length}/1000</span>
            </div>
          </form>
        </section>
      )}

      <button
        type="button"
        onClick={() => setOpen((currentlyOpen) => !currentlyOpen)}
        aria-expanded={open}
        aria-controls="ai-chat-panel"
        aria-label={open ? 'Đóng chat với AI' : 'Mở chat với AI'}
        className="flex h-14 w-14 items-center justify-center rounded-full bg-indigo-600 text-white shadow-lg transition hover:scale-105 hover:bg-indigo-700 focus:outline-none focus:ring-4 focus:ring-indigo-200"
      >
        {open ? <X className="h-6 w-6" /> : <MessageCircle className="h-6 w-6" />}
      </button>
    </div>
  );
};

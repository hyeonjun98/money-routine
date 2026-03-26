'use client';

import { useState, useRef, useEffect } from 'react';
import { MessageCircle, Send, Bot, User } from 'lucide-react';
import apiClient from '@/app/api/client';

interface Message {
  role: 'user' | 'assistant';
  content: string;
  timestamp: Date;
}

export default function ChatPage() {
  const [messages, setMessages] = useState<Message[]>([
    {
      role: 'assistant',
      content: '안녕하세요! AI 소비 상담사입니다. 소비 패턴이나 절약 방법에 대해 무엇이든 물어보세요.',
      timestamp: new Date(),
    },
  ]);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSend = async () => {
    const text = input.trim();
    if (!text || sending) return;

    setInput('');
    const userMsg: Message = { role: 'user', content: text, timestamp: new Date() };
    setMessages((prev) => [...prev, userMsg]);
    setSending(true);

    try {
      const res = await apiClient.post('/api/v1/chat', { message: text }, { timeout: 60000 });
      const reply = res.data?.data?.reply ?? '응답을 받지 못했습니다.';
      setMessages((prev) => [...prev, { role: 'assistant', content: reply, timestamp: new Date() }]);
    } catch (err) {
      console.error('Chat API error:', err);
      setMessages((prev) => [
        ...prev,
        {
          role: 'assistant',
          content: '현재 AI 상담 기능이 준비 중입니다. 잠시 후 다시 시도해주세요.',
          timestamp: new Date(),
        },
      ]);
    } finally {
      setSending(false);
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };

  return (
    <div className="flex flex-col" style={{ height: 'calc(100vh - 8rem)' }}>
      {/* 헤더 */}
      <div className="mb-4">
        <h1 className="text-xl font-bold text-[var(--text-main)]">AI 소비 상담</h1>
        <p className="text-sm text-[var(--text-sub)]">내 소비 데이터를 기반으로 맞춤 상담을 제공합니다.</p>
      </div>

      {/* 채팅 영역 */}
      <div className="flex-1 overflow-y-auto rounded-2xl border border-[var(--line)] bg-white p-4 space-y-4">
        {messages.map((msg, i) => (
          <div key={i} className={`flex gap-3 ${msg.role === 'user' ? 'flex-row-reverse' : ''}`}>
            <div className={`flex h-8 w-8 shrink-0 items-center justify-center rounded-full ${
              msg.role === 'assistant' ? 'bg-[#edf2ff]' : 'bg-[var(--sidebar-surface)]'
            }`}>
              {msg.role === 'assistant'
                ? <Bot className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
                : <User className="h-4 w-4 text-[var(--text-sub)]" strokeWidth={1.8} />
              }
            </div>
            <div className={`max-w-[70%] rounded-2xl px-4 py-2.5 text-sm leading-relaxed whitespace-pre-line break-words ${
              msg.role === 'assistant'
                ? 'bg-[var(--sidebar-surface)] text-[var(--text-main)]'
                : 'bg-[var(--brand)] text-white'
            }`}>
              {msg.content}
            </div>
          </div>
        ))}

        {sending && (
          <div className="flex gap-3">
            <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-[#edf2ff]">
              <Bot className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
            </div>
            <div className="rounded-2xl bg-[var(--sidebar-surface)] px-4 py-2.5">
              <span className="flex gap-1">
                {[0, 1, 2].map((i) => (
                  <span key={i} className="h-2 w-2 rounded-full bg-[var(--text-sub)] animate-bounce"
                    style={{ animationDelay: `${i * 0.15}s` }} />
                ))}
              </span>
            </div>
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      {/* 입력 영역 */}
      <div className="mt-3 flex gap-2">
        <textarea
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder="소비 패턴에 대해 궁금한 점을 물어보세요... (Enter로 전송)"
          rows={2}
          className="flex-1 resize-none rounded-xl border border-[var(--line)] bg-white px-4 py-2.5 text-sm text-[var(--text-main)] placeholder-[var(--text-sub)] focus:outline-none focus:ring-2 focus:ring-[var(--brand)]"
        />
        <button
          onClick={handleSend}
          disabled={!input.trim() || sending}
          className="flex items-center justify-center rounded-xl bg-[var(--brand)] px-4 text-white hover:opacity-90 disabled:opacity-40"
        >
          <Send className="h-4 w-4" strokeWidth={1.8} />
        </button>
      </div>
    </div>
  );
}

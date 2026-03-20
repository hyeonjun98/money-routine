'use client';

import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import { LayoutDashboard, Microscope, FileSearch, MessageCircle, User, LogOut, Receipt, CalendarDays, Lightbulb } from 'lucide-react';
import { useAuthStore } from '@/app/store/authStore';
import { authApi } from '@/app/api/endpoints/auth';

const NAV_ITEMS = [
  { href: '/dashboard', label: '대시보드', icon: LayoutDashboard },
  { href: '/transactions', label: '소비 내역', icon: Receipt },
  { href: '/calendar', label: '캘린더', icon: CalendarDays },
  { href: '/diagnosis', label: '체질 진단', icon: Microscope },
  { href: '/autopsy', label: '소비 부검', icon: FileSearch },
  { href: '/chat', label: 'AI 상담', icon: MessageCircle },
  { href: '/insights', label: '인사이트', icon: Lightbulb },
];

export default function Header() {
  const pathname = usePathname();
  const router = useRouter();
  const { member, clearAuth } = useAuthStore();

  const handleLogout = async () => {
    try {
      await authApi.logout();
    } catch {
      // 서버 오류여도 클라이언트 로그아웃 처리
    } finally {
      clearAuth();
      router.push('/');
    }
  };

  return (
    <header className="sticky top-0 z-50 border-b border-[var(--line)] bg-white/95 backdrop-blur-sm">
      <div className="mx-auto flex h-14 max-w-7xl items-center justify-between px-4 md:px-6">
        {/* 로고 */}
        <Link href="/dashboard" className="flex items-center gap-2">
          <span className="text-base font-bold text-[var(--text-main)]">소비 프로파일러</span>
        </Link>

        {/* 네비게이션 */}
        <nav className="hidden items-center gap-1 md:flex">
          {NAV_ITEMS.map(({ href, label, icon: Icon }) => {
            const active = pathname.startsWith(href);
            return (
              <Link
                key={href}
                href={href}
                className={`flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-sm font-medium transition-colors ${
                  active
                    ? 'bg-[#edf2ff] text-[var(--brand)]'
                    : 'text-[var(--text-sub)] hover:bg-[var(--sidebar-surface)] hover:text-[var(--text-main)]'
                }`}
              >
                <Icon className="h-4 w-4" strokeWidth={1.8} />
                {label}
              </Link>
            );
          })}
        </nav>

        {/* 우측 영역 */}
        <div className="flex items-center gap-2">
          <Link
            href="/my"
            className="flex items-center gap-1.5 rounded-lg px-2 py-1.5 text-sm text-[var(--text-sub)] hover:bg-[var(--sidebar-surface)] hover:text-[var(--text-main)]"
          >
            <User className="h-4 w-4" strokeWidth={1.8} />
            <span className="hidden md:inline">{member?.nickname ?? '마이'}</span>
          </Link>
          <button
            onClick={handleLogout}
            className="flex items-center gap-1.5 rounded-lg px-2 py-1.5 text-sm text-[var(--text-sub)] hover:bg-[#fff0f0] hover:text-red-500"
          >
            <LogOut className="h-4 w-4" strokeWidth={1.8} />
          </button>
        </div>
      </div>
    </header>
  );
}

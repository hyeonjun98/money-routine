import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Money Routine | 소비 분석 리포트",
  description:
    "SSAFY 금융 API(목업) 기반 소비 분석, 이상 소비 패턴 탐지, 구독 관리/해지 알림 대시보드",
  icons: {
    icon: "/MR_Logo.png",
    shortcut: "/MR_Logo.png",
    apple: "/MR_Logo.png",
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="ko">
      <body>{children}</body>
    </html>
  );
}

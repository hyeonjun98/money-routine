import type { Metadata } from "next";
import "./globals.css";
import Providers from "./providers";

export const metadata: Metadata = {
  title: "소비 프로파일러 | 소비 체질 진단 & 부검 리포트",
  description:
    "SSAFY 금융 API 기반 소비 체질 진단, 소비 부검 리포트, AI 소비 상담 챗봇 서비스",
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
      <body>
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}

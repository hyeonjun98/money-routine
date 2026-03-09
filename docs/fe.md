# 프론트엔드 작업 요약 (FE 팀원 인수인계)

> 작성일: 2026-03-06
> 작업자: Claude Code (AI)
> 목적: FE 담당자가 디버깅·수정할 수 있도록 작업 내용 정리

---

## 1. 패키지 추가 설치

기존에 없던 패키지를 추가했습니다.

```bash
pnpm add zustand @tanstack/react-query axios motion recharts
pnpm add -D msw
```

| 패키지 | 용도 |
|--------|------|
| `zustand` | 로그인 상태(토큰, 유저 정보) 전역 관리 |
| `@tanstack/react-query` | API 데이터 페칭·캐싱 |
| `axios` | HTTP 클라이언트 (JWT 자동 첨부) |
| `motion` | 애니메이션 (랜딩 페이지) |
| `recharts` | 도넛 차트, 바 차트 |
| `msw` | API 목킹 (설치만 해둠, 핸들러 미작성) |

---

## 2. 새로 만든 폴더 구조

```
fe/app/
├── api/
│   ├── client.ts              # Axios 인스턴스 (JWT 인터셉터 포함)
│   └── endpoints/
│       ├── auth.ts            # 로그인·회원가입·로그아웃 API
│       ├── dashboard.ts       # 대시보드 5개 API
│       └── sync.ts            # 동기화 API
├── store/
│   └── authStore.ts           # Zustand 로그인 스토어 (localStorage persist)
├── types/
│   ├── auth.ts                # 인증 관련 타입
│   └── dashboard.ts           # 대시보드 관련 타입
├── hooks/
│   └── useDashboard.ts        # 대시보드 React Query 훅 4개
├── lib/
│   ├── formatCurrency.ts      # 금액 포맷 유틸
│   └── formatDate.ts          # 날짜·월 포맷 유틸
├── common/
│   └── Header.tsx             # 공통 상단 헤더 (네비게이션 포함)
├── providers.tsx              # React Query Provider (layout에 주입)
├── (main)/                    # 인증 필요한 페이지 라우트 그룹
│   ├── layout.tsx             # 인증 가드 + Header 포함
│   ├── dashboard/
│   │   ├── page.tsx           # 대시보드 메인 페이지
│   │   └── components/
│   │       ├── MonthSelector.tsx   # 월 선택 컴포넌트
│   │       ├── SummaryCards.tsx    # 4개 요약 카드
│   │       ├── CategoryChart.tsx   # 카테고리별 도넛 차트
│   │       ├── TrendChart.tsx      # 월별 소비 추이 바 차트
│   │       └── TransactionList.tsx # 거래 내역 리스트 + 필터
│   └── settings/
│       └── page.tsx           # 설정·동기화 페이지
└── page.tsx                   # 랜딩/로그인/회원가입 페이지 (/)
```

---

## 3. 파일별 핵심 설명

### `api/client.ts`
- `NEXT_PUBLIC_API_URL` 환경변수 → 없으면 `http://localhost:8080` fallback
- 요청 인터셉터: `localStorage`에서 `accessToken` 꺼내서 `Authorization: Bearer {token}` 자동 첨부
- 응답 인터셉터: 401 → `localStorage` 토큰 삭제 후 `/`로 리다이렉트

```ts
// .env.local에 추가 필요
NEXT_PUBLIC_API_URL=http://localhost:8080
```

---

### `store/authStore.ts`
- `zustand` + `persist` 미들웨어로 **localStorage에 자동 저장**
- 저장 키: `auth-storage`
- 주요 메서드:
  - `setAuth(token, member)` → 토큰 저장 + isLoggedIn = true
  - `clearAuth()` → 토큰 삭제 + isLoggedIn = false

---

### `app/page.tsx` (랜딩 페이지)
- `mode` 상태로 `landing → login | signup` 전환
- 로그인 성공 → `/dashboard` 이동
- 회원가입 성공 → `/settings` 이동 (계좌/카드 연동 유도)
- 이미 로그인 상태면 `/dashboard`로 자동 리다이렉트

---

### `(main)/layout.tsx` (인증 가드)
- `useAuthStore`의 `isLoggedIn`이 false이면 `/`로 리다이렉트
- Header 컴포넌트 포함

---

### `(main)/dashboard/page.tsx`
- 상태: `month` (현재 월), `selectedCategory`, `page`
- **동기화 버튼**: 해당 월 전체 범위로 `POST /api/v1/sync` 호출 → 완료 후 쿼리 무효화
- 로딩 중: `animate-pulse` 스켈레톤 표시

---

### `(main)/dashboard/components/TransactionList.tsx`
- SSAFY 카테고리 ID → 이름 매핑 테이블이 하드코딩되어 있습니다.
  - 서버에서 카테고리 이름을 함께 내려주면 제거 가능합니다.
- `all` 선택 시 `categoryId = null`로 BE에 전달

---

## 4. 환경변수 설정

`.env.local` 파일을 `fe/` 루트에 생성해야 합니다.

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
```

---

## 5. 아직 안 된 것 (추후 작업 필요)

| 항목 | 상태 | 비고 |
|------|:----:|------|
| MSW 핸들러 | ❌ | 설치만 됨, 핸들러 미작성 |
| `/diagnosis` 페이지 | ❌ | LLM 3/9 이후 |
| `/autopsy` 페이지 | ❌ | LLM 3/9 이후 |
| `/chat` 페이지 | ❌ | 팀원 담당 |
| 모바일 하단 네비게이션 | ❌ | Header가 데스크탑 기준 |
| Storybook 스토리 | ❌ | CLAUDE.md 권장사항 |
| React Query Devtools | ❌ | 개발 편의용, 선택 |

---

## 6. 알려진 잠재 이슈

### 인증 API 응답 형태
BE 응답은 `{ success: true, data: {...} }` 래핑 구조입니다.
`api/endpoints/auth.ts`에서 `res.data.data`로 꺼냅니다.
BE 응답 구조가 바뀌면 이 부분을 수정하세요.

### CORS
BE `SecurityConfig`에서 FE 오리진(`http://localhost:3000`)을 허용해야 합니다.
현재 `CorsConfig.java`를 확인·설정 필요합니다.

### `motion/react` import
`motion` 패키지 v12부터 import 경로가 `'motion/react'`입니다.
`'framer-motion'`이 아니니 주의하세요.

### recharts SSR
`CategoryChart`, `TrendChart`는 `'use client'`로 선언되어 있습니다.
`ResponsiveContainer`는 브라우저 환경 필수입니다.

---

## 7. 로컬 실행

```bash
cd fe
pnpm dev     # http://localhost:3000
```

BE가 8080에서 실행 중이어야 실제 API 연동됩니다.

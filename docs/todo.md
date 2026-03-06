# 프로젝트 TODO

## 프로젝트: 소비 프로파일러
> SSAFY 금융 API 기반 소비 체질 진단 + 소비 부검 리포트 + AI 소비 상담 챗봇

### 기술 스택
- BE: Spring Boot + PostgreSQL + Redis
- FE: Next.js (App Router) + Tailwind + Zustand + React Query
- AI: Spring Boot에서 직접 LLM API 호출 (FastAPI 없음)
- 데이터: SSAFY 금융망 API

### 핵심 기능 (확정)
1. **소비 대시보드** - 카테고리별/월별/시간대별 시각화, 기본 통계
2. **소비 체질 진단** - AI 행동 패턴 분석 → 소비 유형 분류 (전체 기간 누적)
3. **소비 부검 리포트** - 월간 포렌식 스타일 종합 분석 보고서
4. **AI 소비 상담 챗봇** - 내 소비 데이터 기반 자연어 질의응답

### 개발 전략
- **기능별 BE+FE 동시 개발** (기능 단위 완성 → 데모 가능한 상태 유지)
- 단, 동기화 서비스는 모든 기능의 기반이므로 BE에서 먼저 완성
- 순서: 동기화 → 대시보드(BE+FE) → 체질진단(BE+FE) → 부검리포트(BE+FE) → 챗봇(팀원)

---

## Phase 0: 기획 확정
- [x] 주제 확정: 소비 프로파일러
- [x] 핵심 기능 4개 확정
- [x] 기능별 상세 스펙 작성 → `docs/md/spec.md`
- [x] 화면 흐름 정의 → `docs/md/screen-flow.md`
- [x] SSAFY 금융망 API 매핑 → `docs/md/api-mapping.md`
- [ ] LLM 선정

## Phase 1: 설계
- [x] ERD / DB 스키마 설계 → `docs/md/erd.md`
- [x] REST API 설계 → `docs/md/api-spec.md`
- [ ] LLM 프롬프트 설계 (체질 진단 / 부검 리포트 / 챗봇)
- [x] Spring Boot 프로젝트 구조 설계

## Phase 2: 백엔드 기반
- [x] 레거시 정리 (WebSocket, S3, BaseEntity 제거)
- [x] 인프라 설정 (BaseTimeEntity, SecurityConfig, RestClientConfig)
- [x] SSAFY 금융망 API 클라이언트 구현 (SsafyApiClient)
- [x] 도메인 엔티티 생성 (Category, Account, Card, Transaction)
- [x] 회원가입 SSAFY 연동 (회원가입 시 userKey 발급)
- [x] 로그인/회원가입 응답 통합 (LoginResponseDto, camelCase)
- [x] 데이터 동기화 서비스 (SyncService — 계좌/카드/거래내역 SSAFY 연동)
- [x] 동기화 컨트롤러 (SyncController — POST /api/v1/sync)
- [x] 개발용 시딩 API (DevSeedService — POST /api/v1/dev/seed)

## Phase 3: 소비 대시보드 (BE + FE) ✅
- [x] BE: 대시보드 통계 API (summary/transactions/trends/daily/hourly)
- [x] FE: 대시보드 페이지 (카테고리 차트, 추이 차트, 거래내역 목록, 동기화 버튼)

## Phase 4: 소비 체질 진단 (BE + FE) — 룰 기반 완료, LLM 대기
- [ ] BE: LLM API 연동 (Gemini 2.5 Flash via GMS — 3/9 계정 발급 후)
- [x] BE: 소비 체질 진단 API — 패턴 감지 룰 기반 구현 (LLM 자리 TODO 명시)
  - 심야/주말/카테고리 편중/소액다빈도/고액저빈도 패턴 감지
- [x] FE: 체질 진단 페이지 (패턴 카드, 개선 제안, 이력 아코디언)

## Phase 5: 소비 부검 리포트 (BE + FE) — 룰 기반 완료, LLM 대기
- [ ] BE: LLM API 연동 (Gemini 2.5 Flash via GMS — 3/9 계정 발급 후)
- [x] BE: 소비 부검 리포트 API — 집계 기반 구현 (LLM 자리 TODO 명시)
  - 카테고리 프로파일 / 일별 타임라인 / 시간대+TOP5 증거 분석
- [x] FE: 부검 리포트 페이지 (카테고리 바, TOP5 지출, 판결문, 전월 대비)

## Phase 6: AI 챗봇
- [ ] BE: AI 챗봇 API (POST /api/v1/chat — LLM 연동 후 구현)
- [x] FE: 챗봇 페이지 골격 (채팅 UI, BE 미구현 대비 fallback 처리)

## Phase 7: 마무리
- [ ] DiagnosisService, AutopsyService 단위 테스트
- [ ] FE Storybook story / MSW 핸들러
- [ ] LLM 프롬프트 설계 및 Gemini 연동 (GMS 계정 발급 후)
- [ ] BE Chat API 구현
- [ ] 배포 환경 구성 (Docker, CI/CD)
- [ ] 버그 수정 + UI 폴리싱
- [ ] 발표자료 준비

---

## 산출물 목록
| 문서 | 경로 | 상태 |
|------|------|:--:|
| 기능별 상세 스펙 | `docs/md/spec.md` | 완료 |
| 화면 흐름 | `docs/md/screen-flow.md` | 완료 |
| SSAFY API 매핑 | `docs/md/api-mapping.md` | 완료 |
| ERD | `docs/md/erd.md` | 완료 |
| REST API 설계 | `docs/md/api-spec.md` | 완료 |

## 현재 진행 상태
> Phase 3~5 구현 완료 (룰 기반). LLM(Gemini 2.5 Flash) 연동 대기 중 (GMS 계정 3/9 예정).
> 다음 작업: GMS 계정 발급 후 Diagnosis/Autopsy LLM 연동 → Chat BE API 구현 → 배포.

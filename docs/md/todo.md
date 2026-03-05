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
- [ ] 데이터 동기화 서비스 (AccountSyncService, CardSyncService, TransactionSyncService)
- [ ] 동기화 컨트롤러 (SyncController)

## Phase 3: 소비 대시보드 (BE + FE)
- [ ] BE: 대시보드 통계 API (카테고리별/월별/시간대별 집계)
- [ ] FE: 대시보드 페이지 (차트, 통계 카드)

## Phase 4: 소비 체질 진단 (BE + FE)
- [ ] BE: LLM API 연동 (Gemini 2.5 Flash via GMS)
- [ ] BE: 소비 체질 진단 API (패턴 감지 → 유형 분류 → 리포트)
- [ ] FE: 체질 진단 페이지

## Phase 5: 소비 부검 리포트 (BE + FE)
- [ ] BE: 소비 부검 리포트 API (월간 포렌식 분석)
- [ ] FE: 부검 리포트 페이지

## Phase 6: AI 챗봇 (팀원 담당)
- [ ] BE: AI 챗봇 API (대화 이력 + 소비 데이터 컨텍스트)
- [ ] FE: 챗봇 페이지

## Phase 7: 마무리
- [ ] 단위/통합 테스트 작성
- [ ] 데모용 테스트 데이터 세팅
- [ ] 배포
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
> Phase 2 백엔드 기반 진행 중. 엔티티/SSAFY API 클라이언트 완료, 다음: 동기화 서비스 구현.

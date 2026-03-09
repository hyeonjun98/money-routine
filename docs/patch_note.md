# Patch Note

---

## [2026-03-06] Session 2 — 버그 수정 + 핵심 기능 전체 구현 (BE + FE)

### Bug Fixes

**BE**
- **로그인/회원가입 응답 불일치 수정**
    - `LoginResponseDto` 신규 추가 — `{accessToken, memberId, email, nickname}` camelCase 통합 반환
    - `DefaultAuthenticationFilter` 응답 형식 수정 (snake_case → camelCase)
    - `signup()` 반환 타입 `void` → `LoginResponseDto`, 가입 직후 토큰 즉시 발급
- **SSAFY 이메일 검증 오류(502) 수정**
    - `SsafyApiClient.createSsafyMember()` 내 `HttpClientErrorException` 별도 처리
    - 잘못된 이메일 → `SSAFY_INVALID_USER_ID (400)` 반환
- **PostgreSQL JPQL 오류(500) 수정**
    - `TransactionRepository` 전체 `FUNCTION('YEAR/MONTH/HOUR', ...)` → `EXTRACT(... FROM ...)` 표준 문법으로 변환

---

### New Features — BE

#### 개발용 데이터 시딩 API
- `POST /api/v1/dev/seed` — SSAFY 계좌/카드 생성 후 3개월치 거래내역 36건 직접 DB 삽입
- 카테고리 7종 분산, 날짜/시간대 랜덤 배분으로 대시보드 테스트 데이터 구성 가능

#### 소비 체질 진단 도메인
- `POST /api/v1/diagnosis` — 최근 6개월 패턴 분석 (동기 처리)
- `GET /api/v1/diagnosis/latest` — 최신 진단 결과
- `GET /api/v1/diagnosis/history` — 전체 이력
- 패턴 감지 로직:
    - 심야 소비(22~04시 비율 ≥15%), 주말 과소비(평일 대비 ≥1.8배)
    - 카테고리 편중(특정 카테고리 ≥40%), 소액 다빈도(월 20건↑), 고액 저빈도(월 5건↑)
- LLM 연동 자리 `// TODO: GMS 연동` 주석으로 명시

#### 소비 부검 리포트 도메인
- `POST /api/v1/autopsy?month=YYYY-MM` — 월간 부검 리포트 생성 (동기 처리)
- `GET /api/v1/autopsy/{year}/{month}` — 특정 월 리포트 조회
- `GET /api/v1/autopsy/list` — 전체 목록 (최신순)
- 분석 데이터:
    - `suspectProfiles` — 카테고리별 지출 비중 JSON
    - `timelineData` — 일별 지출 추이 JSON
    - `evidenceAnalysis` — 시간대별/평일주말/TOP5 단건 지출 JSON
- 동일 월 중복 생성 시 `DUPLICATE_RESOURCE (409)` 반환

---

### New Features — FE

#### 인증 페이지 (`/`)
- 로그인/회원가입 탭 전환 UI
- TLD 포함 이메일 형식 클라이언트 검증
- BE 에러 메시지 직접 표시

#### 공통 기반
- `apiClient` (Axios): JWT 자동 첨부, 401 자동 로그아웃 인터셉터
- `authStore` (Zustand): `accessToken`, `member` 상태 + localStorage 영속화
- `Header`: 4개 메뉴 네비게이션 (대시보드 / 체질진단 / 소비부검 / AI상담)
- 유틸: `formatCurrency`, `formatYearMonth`, `getCurrentYearMonth`

#### 소비 대시보드 (`/dashboard`)
- 월 선택기, 카테고리 파이 차트, 최근 6개월 추이 차트
- 거래내역 목록 (카테고리 필터 + 페이지네이션)
- SSAFY 동기화 버튼

#### 소비 체질 진단 (`/diagnosis`)
- 새로 진단하기 버튼 (POST, 로딩 스피너)
- 패턴 카드 (HIGH/MEDIUM 심각도별 색상 차등)
- 개선 제안 목록, 진단 이력 아코디언

#### 소비 부검 리포트 (`/autopsy`)
- 월 선택 후 부검 시작 (POST)
- 카테고리별 지출 비중 바, TOP 5 지출 증거 목록
- 전월 대비 증감률 표시, 최종 판결문
- 리포트 목록 아코디언 (최신순)

#### AI 소비 상담 (`/chat`)
- 채팅 버블 UI (사용자/어시스턴트)
- Enter 전송 / Shift+Enter 줄바꿈
- BE 미구현 대비 graceful fallback

---

### Documents Updated
- `docs/md/todo.md` — Phase 2~5 체크 업데이트, 현재 진행 상태 수정
- `docs/md/api-spec.md` — 인증 응답 형식 수정, 진단/부검 엔드포인트 실제 구현에 맞게 수정, 공통 응답 형식 및 에러 코드 업데이트
- `docs/md/patch_note.md` — 이 문서

---

### TODO (다음 작업)
- [ ] GMS 계정 발급 (3/9 예정) → Gemini 2.5 Flash LLM 연동
    - `DiagnosisService` 4곳 / `AutopsyService` 4곳 `// TODO: GMS 연동`
- [ ] BE Chat API 구현 (`POST /api/v1/chat`)
- [ ] DiagnosisService, AutopsyService 단위 테스트
- [ ] FE Storybook story / MSW 핸들러
- [ ] 배포 환경 구성 (Docker, CI/CD)

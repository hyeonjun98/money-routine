# Patch Note

---

## [2026-03-06] Session 2 — 버그 수정 + 핵심 기능 구현 (BE + FE)

### Bug Fixes

#### BE
- **로그인 응답 형식 불일치 수정**
  - `DefaultAuthenticationFilter.successfulAuthentication()` 응답을 `{access_token}` (snake_case) → `{accessToken, memberId, email, nickname}` (camelCase) 통합
  - `LoginResponseDto(record)` 신규 추가
- **회원가입 null 응답 수정**
  - `signup()` 반환 타입 `void` → `LoginResponseDto`
  - 가입 즉시 AccessToken + RefreshToken 발급 후 응답
- **SSAFY 이메일 검증 오류(502) 수정**
  - `SsafyApiClient.createSsafyMember()` 내 `HttpClientErrorException` 분리 처리
  - 잘못된 이메일 형식 → `SSAFY_INVALID_USER_ID (400)` 반환
- **PostgreSQL JPQL 호환 오류(500) 수정**
  - `TransactionRepository` 전체 `FUNCTION('YEAR', ...)` → `EXTRACT(YEAR FROM ...)` 변환
  - `MONTH`, `HOUR` 동일하게 적용

---

### New Features

#### BE

##### 개발용 데이터 시딩 API (`POST /api/v1/dev/seed`)
- SSAFY 계좌/카드 자동 생성 후 3개월치 거래내역 36건 직접 DB 삽입
- 카테고리 7종 분산, 날짜/시간대 랜덤 배분으로 대시보드 차트 테스트 가능
- `DevSeedService`, `DevSeedController`, `DevSeedResponseDto`

##### 소비 체질 진단 도메인
- **엔티티**: `DiagnosisResult`, `DiagnosisPattern`, `DiagnosisStatus`
  - Dirty Checking: `complete()`, `fail()` 도메인 메서드
- **서비스** `DiagnosisService`:
  - 최근 6개월 거래내역 패턴 분석
  - `detectTimePatterns()`: 심야 소비(22~04시 ≥15%), 주말 과소비(평일 대비 ≥1.8배)
  - `detectCategoryPatterns()`: 특정 카테고리 편중(≥40%)
  - `detectAmountPatterns()`: 소액 다빈도(월 20건↑), 고액 저빈도(월 5건↑)
  - LLM 연동 자리 `// TODO: GMS 연동` 주석으로 명시
- **API**: `POST /api/v1/diagnosis`, `GET /api/v1/diagnosis/latest`, `GET /api/v1/diagnosis/history`

##### 소비 부검 리포트 도메인
- **엔티티**: `AutopsyReport`, `AutopsyStatus`
  - 유니크 제약: `(member_id, target_year, target_month)`
  - Dirty Checking: `complete()`, `fail()` 도메인 메서드
- **서비스** `AutopsyService`:
  - `buildSuspectProfiles()`: 카테고리별 지출 비중 JSON
  - `buildTimelineData()`: 일별 지출 추이 JSON
  - `buildEvidenceAnalysis()`: 시간대별/평일주말 지출, TOP 5 단건 JSON
  - caseSummary, investigationResult, verdict LLM 자리 명시
- **API**: `POST /api/v1/autopsy?month=YYYY-MM`, `GET /api/v1/autopsy/list`, `GET /api/v1/autopsy/{year}/{month}`
- 동일 월 중복 생성 시 `DUPLICATE_RESOURCE (409)` 반환

#### FE

##### 인증 페이지 (`/`)
- 로그인/회원가입 탭 전환 UI
- TLD 포함 이메일 정규식 클라이언트 검증 (`user@example.com`)
- BE 에러 메시지 직접 표시

##### 공통 기반
- `apiClient` (Axios): JWT 자동 첨부, 401 시 자동 로그아웃 인터셉터
- `authStore` (Zustand): `accessToken`, `member` 상태 + localStorage 영속화
- `Header`: 4개 메뉴 네비게이션 (대시보드 / 체질진단 / 소비부검 / AI상담)
- `formatCurrency`, `formatDate`, `formatYearMonth`, `getCurrentYearMonth` 유틸

##### 소비 대시보드 (`/dashboard`)
- 월 선택기, 카테고리 파이 차트, 최근 6개월 추이 차트
- 거래내역 목록 (카테고리 필터 + 페이지네이션)
- SSAFY 동기화 버튼 (useMutation)

##### 소비 체질 진단 (`/diagnosis`)
- 새로 진단하기 버튼 (POST 호출, 로딩 스피너)
- 패턴 카드 (HIGH/MEDIUM 심각도별 색상 차등)
- 개선 제안 목록, 진단 이력 아코디언

##### 소비 부검 리포트 (`/autopsy`)
- 월 선택 후 부검 시작 (POST 호출)
- 카테고리별 지출 비중 바 차트, TOP 5 지출 증거 목록
- 전월 대비 증감률, 최종 판결문 표시
- 리포트 목록 아코디언 (최신순)

##### AI 소비 상담 (`/chat`)
- 실시간 채팅 UI (사용자/어시스턴트 버블)
- Enter 전송, Shift+Enter 줄바꿈
- BE 미구현 상태 graceful fallback 메시지

---

### TODO (다음 작업)
- [ ] Gemini 2.5 Flash LLM 연동 (3/9 이후 GMS 계정 발급 후)
  - DiagnosisService `// TODO: GMS 연동` 4곳
  - AutopsyService `// TODO: GMS 연동` 4곳
- [ ] BE Chat API 구현 (`POST /api/v1/chat`)
- [ ] DiagnosisService, AutopsyService 단위 테스트
- [ ] FE Storybook story, MSW 핸들러
- [ ] 배포 환경 구성 (Docker, CI/CD)

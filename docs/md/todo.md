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

### 프론트 목업 참고 사항
- fe/에 기존 "머니루틴" 목업이 있으나 **참고용 예시**
- 프로젝트 구조, 컴포넌트 패턴, 스타일링 컨벤션만 활용
- 데이터 모델, API 구조, 페이지 구성, 핵심 기능 UI는 우리 기획에 맞게 새로 설계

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
- [ ] Spring Boot 프로젝트 구조 설계

## Phase 2: 백엔드 코어 (3~6일)
- [ ] Spring Boot 프로젝트 초기 세팅 (PostgreSQL, Redis)
- [ ] 인증 (회원가입/로그인)
- [ ] SSAFY 금융망 API 연동 (계좌/카드/거래내역)
- [ ] 거래내역 저장 + 카테고리 분류
- [ ] 대시보드 통계 API

## Phase 3: AI 기능 (7~10일)
- [ ] LLM API 연동
- [ ] 소비 체질 진단 API (패턴 감지 → 유형 분류 → 리포트)
- [ ] 소비 부검 리포트 API (월간 포렌식 분석)
- [ ] AI 챗봇 API (대화 이력 + 소비 데이터 컨텍스트)

## Phase 4: 프론트엔드 (11~14일)
- [ ] 페이지 구조 재설계 (대시보드/체질진단/부검리포트/챗봇)
- [ ] 소비 대시보드 페이지
- [ ] 소비 체질 진단 페이지
- [ ] 소비 부검 리포트 페이지
- [ ] AI 챗봇 페이지
- [ ] 실제 API 연동

## Phase 5: 마무리 (15~18일)
- [ ] 데모용 테스트 데이터 세팅
- [ ] 배포
- [ ] 버그 수정 + UI 폴리싱
- [ ] 발표자료 준비

---

## 산출물 목록
| 문서 | 경로 | 상태 |
|------|------|:--:|
| 기능별 상세 스펙 | `docs/md/spec.md` | 완료 (리뷰 필요) |
| 화면 흐름 | `docs/md/screen-flow.md` | 완료 (리뷰 필요) |
| SSAFY API 매핑 | `docs/md/api-mapping.md` | 완료 (리뷰 필요) |
| ERD | `docs/md/erd.md` | 완료 (리뷰 필요) |
| REST API 설계 | `docs/md/api-spec.md` | 완료 (리뷰 필요) |

## 현재 진행 상태
> Phase 0~1 문서 작성 완료. 리뷰 후 Phase 2(코드) 진행 예정.

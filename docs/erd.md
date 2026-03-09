# ERD / DB 스키마 설계

## 데이터베이스: PostgreSQL

---

## 테이블 목록

| 테이블 | 설명 |
|--------|------|
| member | 사용자 (기존 Member 엔티티 확장) |
| account | 수시입출금 계좌 |
| card | 카드 |
| transaction | 거래내역 (계좌+카드 통합) |
| category | 소비 카테고리 |
| diagnosis_result | 체질 진단 결과 |
| diagnosis_pattern | 진단에서 감지된 패턴 |
| autopsy_report | 부검 리포트 |
| chat_session | 챗봇 대화 세션 (팀원 담당) |
| chat_message | 챗봇 메시지 (팀원 담당) |

---

## 테이블 상세

### member
> 기존 Member 엔티티 기반. ssafy_user_key 추가.
```sql
CREATE TABLE member (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(100) NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL,
    nickname        VARCHAR(50) NOT NULL UNIQUE,
    profile_url     VARCHAR(255),
    ssafy_user_key  VARCHAR(100),                    -- SSAFY userKey (금융망 API 호출용)
    created_at      TIMESTAMP DEFAULT NOW(),
    modified_at     TIMESTAMP DEFAULT NOW()
);
```

### account
```sql
CREATE TABLE account (
    id              BIGSERIAL PRIMARY KEY,
    member_id       BIGINT NOT NULL REFERENCES member(id),
    account_no      VARCHAR(50) NOT NULL,             -- SSAFY 계좌번호
    bank_code       VARCHAR(10) NOT NULL,             -- 은행코드
    bank_name       VARCHAR(50),                      -- 은행명
    account_name    VARCHAR(100),                     -- 상품명
    account_balance BIGINT DEFAULT 0,                 -- 잔액 (캐싱)
    last_synced_at  TIMESTAMP,                        -- 마지막 동기화 시점
    created_at      TIMESTAMP DEFAULT NOW(),
    modified_at     TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_account_member_id ON account(member_id);
CREATE UNIQUE INDEX idx_account_member_account_no ON account(member_id, account_no);
```

### card
```sql
CREATE TABLE card (
    id              BIGSERIAL PRIMARY KEY,
    member_id       BIGINT NOT NULL REFERENCES member(id),
    card_no         VARCHAR(50) NOT NULL,             -- SSAFY 카드번호
    card_name       VARCHAR(100),                     -- 카드 상품명
    card_issuer     VARCHAR(50),                      -- 카드사명
    withdrawal_account_no VARCHAR(50),                -- 결제 계좌
    card_expiry_date VARCHAR(10),                     -- 만료일
    last_synced_at  TIMESTAMP,                        -- 마지막 동기화 시점
    created_at      TIMESTAMP DEFAULT NOW(),
    modified_at     TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_card_member_id ON card(member_id);
CREATE UNIQUE INDEX idx_card_member_card_no ON card(member_id, card_no);
```

### category
```sql
CREATE TABLE category (
    id              BIGSERIAL PRIMARY KEY,
    category_id     VARCHAR(50) NOT NULL UNIQUE,      -- SSAFY categoryId~~~~
    category_name   VARCHAR(100) NOT NULL,            -- 주유, 대형마트, 교통 등
    description     VARCHAR(255)
);

-- 초기 데이터 (SSAFY 고정 7개)
-- 주유, 대형마트, 교통, 교육/육아, 통신, 해외, 생활
```

### transaction
```sql
CREATE TABLE transaction (
    id                      BIGSERIAL PRIMARY KEY,
    member_id               BIGINT NOT NULL REFERENCES member(id),
    transaction_unique_no   VARCHAR(50) NOT NULL,     -- SSAFY 거래고유번호 (중복 방지)
    source_type             VARCHAR(10) NOT NULL,     -- 'CARD' 또는 'ACCOUNT'
    source_id               VARCHAR(50) NOT NULL,     -- 카드번호 또는 계좌번호
    transaction_date        DATE NOT NULL,            -- 거래일
    transaction_time        TIME,                     -- 거래시각
    transaction_type        VARCHAR(10),              -- 입금/출금 (계좌), 결제 (카드)
    amount                  BIGINT NOT NULL,          -- 거래금액
    merchant_name           VARCHAR(200),             -- 가맹점명
    category_id             VARCHAR(50) REFERENCES category(category_id),  -- SSAFY 카테고리
    sub_category            VARCHAR(100),             -- 세부 분류 (merchantName 기반, 우리가 분류)
    memo                    VARCHAR(255),             -- 거래 메모
    discount_amount         BIGINT DEFAULT 0,         -- 할인금액 (카드)
    created_at              TIMESTAMP DEFAULT NOW()   -- 거래 자체는 수정 불가, modified_at 없음
);

CREATE UNIQUE INDEX idx_transaction_unique ON transaction(member_id, transaction_unique_no);
CREATE INDEX idx_transaction_member_date ON transaction(member_id, transaction_date DESC);
CREATE INDEX idx_transaction_member_category ON transaction(member_id, category_id);
CREATE INDEX idx_transaction_member_month ON transaction(member_id, transaction_date);
```

### diagnosis_result
```sql
CREATE TABLE diagnosis_result (
    id              BIGSERIAL PRIMARY KEY,
    member_id       BIGINT NOT NULL REFERENCES member(id),
    status          VARCHAR(20) NOT NULL DEFAULT 'PROCESSING',  -- PROCESSING / COMPLETED / FAILED
    type_name       VARCHAR(100),                    -- 체질 유형명 (예: "심야 충동 소비형")
    type_description TEXT,                           -- 유형 설명
    analysis_summary TEXT,                           -- AI 분석 요약
    improvement_suggestions JSONB,                   -- AI 개선 제안 (JSON 배열)
    data_period_start DATE,                          -- 분석 대상 기간 시작
    data_period_end DATE,                            -- 분석 대상 기간 끝
    transaction_count INT,                           -- 분석에 사용된 거래 건수
    created_at      TIMESTAMP DEFAULT NOW(),
    modified_at     TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_diagnosis_result_member ON diagnosis_result(member_id, created_at DESC);
```

### diagnosis_pattern
```sql
CREATE TABLE diagnosis_pattern (
    id                  BIGSERIAL PRIMARY KEY,
    diagnosis_id        BIGINT NOT NULL REFERENCES diagnosis_result(id) ON DELETE CASCADE,
    pattern_type        VARCHAR(50) NOT NULL,         -- 'TIME', 'CATEGORY', 'FREQUENCY', 'AMOUNT'
    pattern_name        VARCHAR(100) NOT NULL,        -- 패턴명 (예: "심야 충동 소비")
    description         TEXT NOT NULL,                -- 패턴 설명
    evidence_data       JSONB,                        -- 근거 데이터 (수치, 차트용)
    severity            VARCHAR(20) DEFAULT 'MEDIUM'  -- LOW, MEDIUM, HIGH
);

CREATE INDEX idx_diagnosis_pattern_diagnosis ON diagnosis_pattern(diagnosis_id);
```

### autopsy_report
```sql
CREATE TABLE autopsy_report (
    id              BIGSERIAL PRIMARY KEY,
    member_id       BIGINT NOT NULL REFERENCES member(id),
    status          VARCHAR(20) NOT NULL DEFAULT 'PROCESSING',  -- PROCESSING / COMPLETED / FAILED
    target_year     INT NOT NULL,                     -- 대상 년도
    target_month    INT NOT NULL,                     -- 대상 월
    total_spent     BIGINT,                           -- 총 소비액
    transaction_count INT,                            -- 거래 건수
    prev_month_spent BIGINT,                          -- 전월 소비액
    case_summary    TEXT,                             -- 사건 개요 (AI 생성)
    suspect_profiles JSONB,                           -- 용의자 프로파일 (JSON)
    timeline_data   JSONB,                            -- 범행 타임라인 데이터 (JSON)
    evidence_analysis JSONB,                          -- 증거 분석 (JSON)
    investigation_result TEXT,                        -- 수사 결과 (AI 생성)
    verdict         TEXT,                             -- 판결 및 개선안 (AI 생성)
    created_at      TIMESTAMP DEFAULT NOW(),
    modified_at     TIMESTAMP DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_autopsy_report_member_month ON autopsy_report(member_id, target_year, target_month);  -- 재생성 시 UPDATE 방식으로 덮어씀
CREATE INDEX idx_autopsy_report_member ON autopsy_report(member_id, created_at DESC);
```

### chat_session (팀원 담당 - 후순위)
```sql
CREATE TABLE chat_session (
    id              BIGSERIAL PRIMARY KEY,
    member_id       BIGINT NOT NULL REFERENCES member(id),
    title           VARCHAR(200),                     -- 세션 제목 (첫 질문 기반 자동 생성)
    created_at      TIMESTAMP DEFAULT NOW(),
    modified_at     TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_chat_session_member ON chat_session(member_id, modified_at DESC);
```

### chat_message (팀원 담당 - 후순위)
```sql
CREATE TABLE chat_message (
    id              BIGSERIAL PRIMARY KEY,
    session_id      BIGINT NOT NULL REFERENCES chat_session(id) ON DELETE CASCADE,
    role            VARCHAR(20) NOT NULL,             -- 'USER' 또는 'ASSISTANT'
    content         TEXT NOT NULL,                    -- 메시지 내용
    created_at      TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_chat_message_session ON chat_message(session_id, created_at);
```

---

## ERD 관계도

```
member
  │
  ├── 1:N ── account
  ├── 1:N ── card
  ├── 1:N ── transaction ──── N:1 ── category
  ├── 1:N ── diagnosis_result
  │              └── 1:N ── diagnosis_pattern
  ├── 1:N ── autopsy_report
  └── 1:N ── chat_session (팀원 담당)
                 └── 1:N ── chat_message
```

---

## Redis 사용 계획

| 용도 | Key 패턴 | TTL | 설명 |
|------|---------|-----|------|
| Refresh Token | `RT:{email}` | 14일 | 리프레시 토큰 저장 (기존 구현) |
| Token Blacklist | `BL:{accessToken}` | 토큰 남은 만료시간 | 로그아웃 시 액세스 토큰 무효화 (기존 구현) |
| 대시보드 캐시 | `dashboard:{memberId}:{month}` | 10min | 대시보드 집계 결과 |
| API Rate Limit | `ratelimit:{memberId}` | 1min | SSAFY API 호출 제한 |
| LLM 응답 캐시 | `llm:{hash}` | 1h | 동일 요청 캐싱 |

---

## 데이터 흐름 요약

```
SSAFY 금융망 API
      │
      │ (동기화)
      ▼
  transaction 테이블 (우리 DB에 캐싱)
      │
      ├── 집계 쿼리 → 대시보드 표시
      ├── 패턴 분석 + LLM → diagnosis_result + diagnosis_pattern
      ├── 월간 집계 + LLM → autopsy_report
      └── 컨텍스트 주입 + LLM → chat_message (팀원 담당)
```
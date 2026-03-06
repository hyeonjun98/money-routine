# SSAFY 금융망 API 매핑

## 사용 API 목록

### 인증/사용자 (2.2)

| SSAFY API | 우리 서비스 용도 | 호출 시점 |
|-----------|---------------|----------|
| 2.2.1 사용자 계정 생성 `POST /member` | 회원가입 | 회원가입 시 |
| 2.2.2 사용자 계정 조회 `POST /member/search` | 로그인 시 userKey 조회 | 로그인 시 |

### 수시입출금 계좌 (2.4)

| SSAFY API | 우리 서비스 용도 | 호출 시점 |
|-----------|---------------|----------|
| 2.4.3 계좌 생성 `createDemandDepositAccount` | 데모용 계좌 생성 | 초기 세팅 |
| 2.4.4 계좌 목록 조회 `inquireDemandDepositAccountList` | 연동 계좌 목록 표시 | 설정 페이지, 대시보드 |
| 2.4.5 계좌 단건 조회 `inquireDemandDepositAccount` | 계좌 상세 정보 | 설정 페이지 |
| 2.4.7 잔액 조회 `inquireDemandDepositAccountBalance` | 현재 잔액 표시 | 대시보드 |
| 2.4.12 거래내역 조회 `inquireTransactionHistoryList` | **계좌 소비 데이터 수집** | 동기화 시, 대시보드 |

### 카드 (2.8)

| SSAFY API | 우리 서비스 용도 | 호출 시점 |
|-----------|---------------|----------|
| 2.8.1 카테고리 조회 `inquireCategoryList` | 카테고리 목록 캐싱 | 서버 시작 시 1회 |
| 2.8.6 카드 생성 `createCreditCard` | 데모용 카드 생성 | 초기 세팅 |
| 2.8.7 내 카드 목록 조회 `inquireSignUpCreditCardList` | 연동 카드 목록 | 설정 페이지, 대시보드 |
| 2.8.9 카드 결제 `createCreditCardTransaction` | 데모 거래 데이터 생성 | 초기 세팅 |
| 2.8.10 카드 결제 내역 조회 `inquireCreditCardTransactionList` | **카드 소비 데이터 수집** | 동기화 시, 대시보드 |
| 2.8.12 청구서 조회 `inquireCreditCardBillingStatement` | 월별 카테고리 합계 | 부검 리포트 |

### 데모 데이터 세팅 (2.4 + 2.8)

| SSAFY API | 용도 |
|-----------|------|
| 2.4.1 상품 등록 `createDemandDeposit` | 수시입출금 상품 생성 |
| 2.4.3 계좌 생성 | 데모 계좌 생성 |
| 2.4.9 입금 `updateDemandDepositAccountDeposit` | 데모 잔액 세팅 |
| 2.8.2 가맹점 등록 `createMerchant` | 데모 가맹점 생성 |
| 2.8.4 카드 상품 등록 `createCreditCardProduct` | 데모 카드 상품 생성 |
| 2.8.6 카드 생성 | 데모 카드 생성 |
| 2.8.9 카드 결제 | 데모 결제 내역 생성 |

---

## 사용하지 않는 API

| 섹션 | 이유 |
|------|------|
| 2.1 앱 관리 (API KEY) | 수동 발급 (1회) |
| 2.3 공통 (은행코드/통화코드) | 하드코딩 가능 |
| 2.5 예금 | 소비 분석과 무관 |
| 2.6 적금 | 소비 분석과 무관 |
| 2.7 대출 | 소비 분석과 무관 |
| 2.8.3 카드사 조회 | 하드코딩 가능 |
| 2.8.8 가맹점 목록 조회 | 초기 세팅 후 불필요 |
| 2.8.11 카드 결제 취소 | 불필요 |
| 2.8.13 결제 계좌 수정 | 불필요 |
| 2.9 1원 인증 | 모의 데이터라 실익 없음 |
| 2.10 환율 | 소비 분석과 무관 |
| 2.11 환전 | 소비 분석과 무관 |
| 2.12 외화 수시입출금 | 소비 분석과 무관 |
| 2.13 거래내역 메모 | 우리 DB에서 관리 |

---

## 기능별 API 호출 흐름

### 회원가입 → 초기 세팅
```
1. POST /member (사용자 등록) → userKey 획득
2. inquireDemandDepositAccountList (기존 계좌 확인)
3. inquireSignUpCreditCardList (기존 카드 확인)
4. [데모 세팅이 필요하면]
   - createDemandDeposit → createDemandDepositAccount
   - createMerchant (여러 개)
   - createCreditCardProduct → createCreditCard
   - createCreditCardTransaction (여러 건)
```

### 거래내역 동기화
```
1. inquireSignUpCreditCardList → 카드 목록
2. 각 카드별: inquireCreditCardTransactionList (startDate~endDate)
3. inquireDemandDepositAccountList → 계좌 목록
4. 각 계좌별: inquireTransactionHistoryList (startDate~endDate, transactionType=D)
5. 결과를 우리 DB에 저장 (중복 체크: transactionUniqueNo 기준)
```

### 대시보드 조회
```
1. DB에서 해당 월 거래내역 조회 (이미 동기화된 데이터)
2. 카테고리별/일별/시간대별 집계 (DB 쿼리)
3. 전월 데이터도 함께 조회 (증감 계산)
```

### 체질 진단
```
1. DB에서 전체 기간 거래내역 조회
2. 서버에서 패턴 분석 (시간대별, 카테고리별, 빈도 등)
3. 분석 결과 + 거래 요약 → LLM API 호출
4. LLM 응답 (체질 유형 + 설명 + 개선안) → DB 저장
5. 결과 반환
```

### 부검 리포트
```
1. DB에서 해당 월 + 전월 거래내역 조회
2. 서버에서 통계 집계 (카테고리별, 일별, 시간대별, 가맹점별)
3. 집계 데이터 → LLM API 호출 (포렌식 스타일 분석 요청)
4. LLM 응답 (리포트 각 섹션) → DB 저장
5. 결과 반환
```

### 챗봇 대화
```
1. 사용자 메시지 수신
2. DB에서 사용자 거래내역 요약 조회 (최근 3개월)
3. 시스템 프롬프트 + 데이터 요약 + 대화 이력 + 사용자 메시지 → LLM API 호출
4. LLM 응답 → 대화 이력에 저장
5. 응답 반환 (스트리밍)
```

---

## 공통 헤더 구성 (모든 SSAFY API 요청)

```json
{
  "Header": {
    "apiName": "{API명}",
    "transmissionDate": "YYYYMMDD",
    "transmissionTime": "HHMMSS",
    "institutionCode": "00100",
    "fintechAppNo": "001",
    "apiServiceCode": "{API명}",
    "institutionTransactionUniqueNo": "YYYYMMDDHHMMSS + 6자리 랜덤",
    "apiKey": "{발급받은 API KEY}",
    "userKey": "{사용자별 KEY}"
  }
}
```

### 주의사항
- `institutionTransactionUniqueNo`는 매 요청마다 **고유값** 생성 필수 (20자리)
- `transmissionTime`은 실제 시간 **±5분 이내**
- `apiName`과 `apiServiceCode`는 **URL 마지막 path와 동일**

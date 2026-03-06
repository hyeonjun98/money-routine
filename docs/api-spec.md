# REST API 설계 (BE ↔ FE)

## Base URL
```
/api/v1
```

## 인증 방식
- JWT Bearer Token
- Header: `Authorization: Bearer {token}`

---

## 공통 응답 형식

모든 API는 `ApiResponse<T>` 포맷으로 응답합니다.

```json
// 성공
{ "success": true, "data": { ... }, "error": null }

// 실패
{ "success": false, "data": null, "error": { "code": "NOT_FOUND_RESOURCE", "message": "해당 리소스가 존재하지 않습니다." } }
```

---

## 1. 인증 API

### POST /api/v1/auth/signup
회원가입 (SSAFY 금융망 사용자 등록 + 토큰 즉시 발급)

**Request**
```json
{
  "email": "user@example.com",
  "password": "password123",
  "nickname": "홍길동"
}
```

**Response** `200 OK`
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "memberId": 1,
    "email": "user@example.com",
    "nickname": "홍길동"
  },
  "error": null
}
```
> RefreshToken은 httpOnly 쿠키로 설정됩니다. 이메일은 TLD 포함 형식이어야 합니다(예: user@example.com).

### POST /api/v1/auth/login
로그인 (Spring Security Filter 처리)

**Request**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response** `200 OK`
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "memberId": 1,
    "email": "user@example.com",
    "nickname": "홍길동"
  },
  "error": null
}
```
> RefreshToken은 httpOnly 쿠키로 설정됩니다.

### GET /api/v1/auth/me
현재 사용자 정보 조회

**Response** `200 OK`
```json
{
  "success": true,
  "data": {
    "memberId": 1,
    "email": "user@example.com",
    "nickname": "홍길동",
    "profileUrl": null
  },
  "error": null
}
```

---

## 2. 계좌/카드 API

### GET /api/v1/accounts
연동 계좌 목록 조회

**Response** `200 OK`
```json
{
  "accounts": [
    {
      "id": 1,
      "accountNo": "0012345678901",
      "bankCode": "999",
      "bankName": "싸피은행",
      "accountName": "수시입출금",
      "balance": 3500000,
      "lastSyncedAt": "2026-03-04T10:30:00"
    }
  ]
}
```

### GET /api/v1/cards
연동 카드 목록 조회

**Response** `200 OK`
```json
{
  "cards": [
    {
      "id": 1,
      "cardNo": "1234567890123456",
      "cardName": "KB 국민카드",
      "cardIssuer": "KB국민카드",
      "expiryDate": "2028-12",
      "lastSyncedAt": "2026-03-04T10:30:00"
    }
  ]
}
```

### POST /api/v1/sync
거래내역 동기화 (SSAFY API → 우리 DB)

**Request**
```json
{
  "startDate": "2026-01-01",
  "endDate": "2026-03-04"
}
```

**Response** `200 OK`
```json
{
  "success": true,
  "data": {
    "syncedTransactions": 48,
    "newTransactions": 12,
    "syncedAt": "2026-03-04T10:35:00"
  },
  "error": null
}
```

---

## 개발용 API (dev 전용)

### POST /api/v1/dev/seed
테스트용 데이터 시딩 (SSAFY 계좌/카드 생성 + 3개월치 거래내역 36건 삽입)

**Response** `200 OK`
```json
{
  "success": true,
  "data": {
    "accountNo": "0012345678901",
    "cardNo": "1234-5678-9012-3456",
    "insertedTransactions": 36
  },
  "error": null
}
```

---

## 3. 대시보드 API

### GET /api/v1/dashboard/summary?month=2026-02
월간 소비 요약

**Response** `200 OK`
```json
{
  "month": "2026-02",
  "totalSpent": 710200,
  "prevMonthSpent": 674000,
  "changePercent": 5.4,
  "transactionCount": 16,
  "topCategory": {
    "categoryName": "생활",
    "amount": 320000,
    "percent": 45.1
  },
  "categorySummary": [
    {
      "categoryId": "CG-9ca85f66311a23d",
      "categoryName": "생활",
      "amount": 320000,
      "count": 8,
      "percent": 45.1,
      "prevMonthAmount": 280000,
      "changePercent": 14.3
    }
  ]
}
```

### GET /api/v1/dashboard/transactions?month=2026-02&category=all&page=1&size=20
월간 거래내역 조회

**Query Parameters**
| 파라미터 | 필수 | 설명 |
|---------|:--:|------|
| month | Y | 대상 월 (YYYY-MM) |
| category | N | 카테고리 필터 (all이면 전체) |
| page | N | 페이지 (기본 1) |
| size | N | 페이지 크기 (기본 20) |

**Response** `200 OK`
```json
{
  "transactions": [
    {
      "id": 1,
      "transactionDate": "2026-02-28",
      "transactionTime": "19:30:00",
      "merchantName": "배달의민족",
      "categoryName": "생활",
      "amount": 24500,
      "sourceType": "CARD",
      "cardName": "KB 국민카드",
      "discountAmount": 500
    }
  ],
  "pagination": {
    "page": 1,
    "size": 20,
    "totalElements": 16,
    "totalPages": 1
  }
}
```

### GET /api/v1/dashboard/trends?months=6
월별 소비 추이

**Response** `200 OK`
```json
{
  "trends": [
    {
      "month": "2025-09",
      "totalSpent": 620000,
      "transactionCount": 14
    },
    {
      "month": "2025-10",
      "totalSpent": 680000,
      "transactionCount": 18
    }
  ]
}
```

### GET /api/v1/dashboard/daily?month=2026-02
일별 소비 데이터 (달력 뷰용)

**Response** `200 OK`
```json
{
  "daily": [
    {
      "date": "2026-02-01",
      "totalSpent": 45000,
      "transactionCount": 3
    }
  ]
}
```

### GET /api/v1/dashboard/hourly?month=2026-02
시간대별 소비 분포

**Response** `200 OK`
```json
{
  "hourly": [
    { "hour": 0, "amount": 0, "count": 0 },
    { "hour": 1, "amount": 0, "count": 0 },
    { "hour": 12, "amount": 125000, "count": 4 }
  ]
}
```

---

## 4. 소비 체질 진단 API

### POST /api/v1/diagnosis
체질 진단 실행 (최근 6개월 거래 분석, 동기 처리)

**Response** `200 OK`
```json
{
  "success": true,
  "data": {
    "id": 5,
    "status": "COMPLETED",
    "typeName": "심야 충동 소비형",
    "typeDescription": "전체 결제의 28%가 심야 시간대에 발생합니다.",
    "analysisSummary": "분석 기간 총 48건, 총 1,250,000원 지출. 주요 패턴 2개 감지.",
    "improvementSuggestions": "[\"심야 시간대 결제 전 '24시간 룰' 적용하기\",\"커피·편의점 소비 주간 예산 설정하기\"]",
    "dataPeriodStart": "2025-09-06",
    "dataPeriodEnd": "2026-03-06",
    "transactionCount": 48,
    "createdAt": "2026-03-06T10:40:00",
    "patterns": [
      {
        "id": 1,
        "patternType": "TIME",
        "patternName": "심야 충동 소비",
        "description": "전체 결제의 28.0%가 심야(22시~04시)에 발생합니다.",
        "evidenceData": "{\"lateNightCount\":13,\"totalCount\":48,\"ratio\":28.0}",
        "severity": "HIGH"
      }
    ]
  },
  "error": null
}
```
> 거래내역이 없으면 404 반환. `improvementSuggestions`는 JSON 배열 문자열.

### GET /api/v1/diagnosis/latest
최신 진단 결과 조회

**Response** `200 OK` — 위 POST 응답과 동일 구조

### GET /api/v1/diagnosis/history
진단 이력 전체 조회 (최신순)

**Response** `200 OK`
```json
{
  "success": true,
  "data": [ /* DiagnosisResult 배열 */ ],
  "error": null
}
```

---

## 5. 소비 부검 리포트 API

### POST /api/v1/autopsy?month=YYYY-MM
부검 리포트 생성 (동기 처리)

**Query Parameters**
| 파라미터 | 필수 | 설명 |
|---------|:--:|------|
| month | Y | 대상 월 (YYYY-MM 형식, 예: 2026-02) |

**Response** `200 OK`
```json
{
  "success": true,
  "data": {
    "id": 3,
    "status": "COMPLETED",
    "targetYear": 2026,
    "targetMonth": 2,
    "totalSpent": 710200,
    "transactionCount": 16,
    "prevMonthSpent": 674000,
    "caseSummary": "2026년 2월 총 710,200원 지출, 전체 16건 결제. 전월 대비 5.4% 증가했습니다. 주요 지출 카테고리는 '생활'입니다.",
    "suspectProfiles": "[{\"categoryId\":\"CG-9ca85f66311a23d\",\"categoryName\":\"생활\",\"amount\":320000,\"percent\":45.1,\"count\":8}]",
    "timelineData": "[{\"date\":\"2026-02-01\",\"amount\":45000,\"count\":3}]",
    "evidenceAnalysis": "{\"timeSlots\":{\"오후(12-18)\":125000},\"weekdayAmount\":480000,\"weekendAmount\":230200,\"topSpending\":[{\"merchant\":\"네이버쇼핑\",\"amount\":189000,\"date\":\"2026-02-14\",\"category\":\"생활\"}]}",
    "investigationResult": "심야 시간대 지출: 45,000원 (6.3%) | 주말 지출: 230,200원 (32.4%) | 소액(1만원 이하) 결제: 4건",
    "verdict": "이번 달 지출이 전월 대비 5.4% 증가했습니다. 지출 항목을 점검해 보세요.",
    "createdAt": "2026-03-06T11:00:00"
  },
  "error": null
}
```
> 동일 월 중복 생성 시 `409 DUPLICATE_RESOURCE` 반환.
> `suspectProfiles`, `timelineData`, `evidenceAnalysis`는 JSON 배열/객체 문자열.

### GET /api/v1/autopsy/{year}/{month}
특정 월 부검 리포트 조회

**Response** `200 OK` — 위 POST 응답과 동일 구조

### GET /api/v1/autopsy/list
부검 리포트 목록 조회 (최신순, 전체)

**Response** `200 OK`
```json
{
  "success": true,
  "data": [ /* AutopsyReport 배열 */ ],
  "error": null
}
```

---

## 6. AI 챗봇 API

### POST /api/v1/chat/sessions
새 대화 세션 생성

**Response** `201 Created`
```json
{
  "sessionId": 7,
  "title": "새 대화",
  "createdAt": "2026-03-04T11:10:00"
}
```

### GET /api/v1/chat/sessions
대화 세션 목록

**Response** `200 OK`
```json
{
  "sessions": [
    {
      "id": 7,
      "title": "이번 달 배달비 관련",
      "lastMessageAt": "2026-03-04T11:15:00",
      "messageCount": 4
    }
  ]
}
```

### POST /api/v1/chat/sessions/{sessionId}/messages
메시지 전송 (SSE 스트리밍 응답)

**Request**
```json
{
  "content": "이번 달 배달 얼마 썼어?"
}
```

**Response** `200 OK` (text/event-stream)
```
data: {"type":"start","messageId":15}

data: {"type":"delta","content":"이번 달"}

data: {"type":"delta","content":" 배달 관련 지출은"}

data: {"type":"delta","content":" 총 87,400원입니다."}

data: {"type":"done","messageId":15}
```

### GET /api/v1/chat/sessions/{sessionId}/messages
대화 이력 조회

**Response** `200 OK`
```json
{
  "messages": [
    {
      "id": 14,
      "role": "USER",
      "content": "이번 달 배달 얼마 썼어?",
      "createdAt": "2026-03-04T11:12:00"
    },
    {
      "id": 15,
      "role": "ASSISTANT",
      "content": "이번 달 배달 관련 지출은 총 87,400원입니다.\n- 배달의민족 5회 (52,400원)\n- 쿠팡이츠 3회 (35,000원)\n지난 달(72,100원) 대비 21.2% 증가했습니다.",
      "createdAt": "2026-03-04T11:12:05"
    }
  ]
}
```

### DELETE /api/v1/chat/sessions/{sessionId}
대화 세션 삭제

**Response** `204 No Content`

---

## 공통 에러 응답

```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "UNAUTHORIZED_MEMBER",
    "message": "인증되지 않은 사용자입니다."
  }
}
```

| HTTP Status | ErrorCode | 설명 |
|:-:|------|------|
| 400 | `SSAFY_INVALID_USER_ID` | SSAFY 금융망 비허용 이메일 형식 |
| 400 | `SSAFY_USER_KEY_NOT_FOUND` | SSAFY userKey 미등록 사용자 |
| 401 | `UNAUTHORIZED_MEMBER` | 인증 필요 |
| 401 | `EXPIRED_TOKEN_ERROR` | 만료된 토큰 |
| 404 | `NOT_FOUND_MEMBER` | 존재하지 않는 사용자 |
| 404 | `NOT_FOUND_RESOURCE` | 해당 리소스 없음 (거래내역, 진단결과 등) |
| 409 | `DUPLICATED_USER` | 중복 이메일 회원가입 |
| 409 | `DUPLICATE_RESOURCE` | 이미 동일한 월 부검 리포트 존재 |
| 500 | `INTERNAL_SERVER_ERROR` | 서버 내부 에러 |
| 502 | `SSAFY_API_ERROR` | SSAFY 금융망 API 호출 실패 |

# ver01_bad - API 요약 (게시글 등록)

## 게시글 등록

**Endpoint**  
`POST /api/posts`

**Request JSON**
```json
{
  "title": "제목",
  "content": "본문 내용",
  "authorName": "작성자명"
}
```
- `title`: 필수
- `content`: 필수
- `authorName`: 선택 (비어 있으면 빈 문자열로 저장)

**Response JSON (201 Created)**
```json
{
  "id": 1,
  "title": "제목",
  "content": "본문 내용",
  "authorName": "작성자명",
  "createdAt": "2025-03-10T12:00:00"
}
```

**Error Response JSON (400 Bad Request - Validation 실패 시)**
```json
{
  "timestamp": "2025-03-10T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "요청값 검증에 실패했습니다",
  "errors": [
    { "field": "title", "message": "제목은 필수입니다" }
  ]
}
```

---

## 게시글 목록 조회

**Endpoint**  
`GET /api/posts`

**Response JSON (200 OK)**
```json
[
  {
    "id": 1,
    "title": "제목",
    "authorName": "작성자명",
    "createdAt": "2025-03-10T12:00:00"
  },
  {
    "id": 2,
    "title": "두 번째 글",
    "authorName": "홍길동",
    "createdAt": "2025-03-10T12:30:00"
  }
]
```
- 빈 목록일 경우 `[]` 반환

---

## 게시글 상세 조회

**Endpoint**  
`GET /api/posts/{id}`

**Response JSON (200 OK)**
```json
{
  "id": 1,
  "title": "제목",
  "content": "본문 내용",
  "authorName": "작성자명",
  "createdAt": "2025-03-10T12:00:00"
}
```

**Response (404 Not Found)**  
존재하지 않는 id일 경우 본문 없음.

---

## 게시글 수정

**Endpoint**  
`PUT /api/posts/{id}`

**Request JSON**
```json
{
  "title": "수정된 제목",
  "content": "수정된 본문 내용",
  "authorName": "작성자명"
}
```
- `title`: 필수
- `content`: 필수
- `authorName`: 선택 (비어 있으면 빈 문자열로 저장)

**Response JSON (200 OK)**
```json
{
  "id": 1,
  "title": "수정된 제목",
  "content": "수정된 본문 내용",
  "authorName": "작성자명",
  "createdAt": "2025-03-10T12:00:00"
}
```

**Response (404 Not Found)**  
존재하지 않는 id일 경우 본문 없음.

**Error Response JSON (400 Bad Request - Validation 실패 시)**  
`요청값 검증` 섹션의 에러 응답 형식과 동일.

---

## 게시글 삭제

**Endpoint**  
`DELETE /api/posts/{id}`

**Response (204 No Content)**  
삭제 성공 시 본문 없음.

**Response (404 Not Found)**  
존재하지 않는 id일 경우 본문 없음.

---

## 작성자만 수정·삭제 가능 (권한 검증)

수정(`PUT /api/posts/{id}`)과 삭제(`DELETE /api/posts/{id}`)는 **작성자만** 허용됩니다.

**판별 방법**  
- 요청 시 **헤더 `X-Author-Name`** 에 현재 사용자(작성자임을 주장하는 값)를 넣어 보냅니다.
- 서버는 해당 게시글의 `authorName`과 `X-Author-Name`을 **일치**하는지 비교합니다.

**막히는 조건**
- `X-Author-Name`이 없거나, 게시글의 작성자(`authorName`)와 **다르면** 수정/삭제가 거부됩니다.
- 게시글 작성자가 비어 있으면(`authorName`이 빈 문자열), `X-Author-Name`도 비어 있거나 없어야 허용됩니다.

**Response (404 Not Found)**  
존재하지 않는 id일 경우 본문 없음.

**에러 응답 JSON (403 Forbidden)**

수정 요청이 작성자가 아닐 때:
```json
{
  "error": "Forbidden",
  "message": "작성자만 수정할 수 있습니다."
}
```

삭제 요청이 작성자가 아닐 때:
```json
{
  "error": "Forbidden",
  "message": "작성자만 삭제할 수 있습니다."
}
```

---

## 요청값 검증 (Validation)

**적용 위치**

| API | DTO | 검증 내용 |
|-----|-----|-----------|
| `POST /api/posts` | `CreatePostRequest` | 제목 필수(`@NotBlank`), 제목 200자 이하(`@Size(max=200)`), 내용 필수, 내용 10000자 이하(`@Size(max=10000)`), 작성자명 100자 이하(`@Size(max=100)`) |
| `PUT /api/posts/{id}` | `UpdatePostRequest` | 위와 동일 |

- 검증 실패 시 `GlobalExceptionHandler`가 `MethodArgumentNotValidException`을 받아 400 응답과 아래 JSON을 반환합니다.

**에러 응답 JSON (400 Bad Request) – 필수값 누락 등**
```json
{
  "timestamp": "2025-03-10T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "요청값 검증에 실패했습니다",
  "errors": [
    { "field": "title", "message": "제목은 필수입니다" },
    { "field": "content", "message": "내용은 필수입니다" }
  ]
}
```

**에러 응답 JSON (400 Bad Request) – 길이 초과 예시**
```json
{
  "timestamp": "2025-03-10T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "요청값 검증에 실패했습니다",
  "errors": [
    { "field": "title", "message": "제목은 200자 이하여야 합니다" }
  ]
}
```


# 게시글 등록 API (구조화 프롬프트 결과)

## API Summary

### 게시글 등록

**Endpoint**  
`POST /api/posts`

**HTTP Method**  
`POST`

**Request JSON**
```json
{
  "title": "제목 예시",
  "content": "본문 내용 예시",
  "authorId": 1
}
```
- `authorId`: 작성자 식별자 (Long, 필수). 수정/삭제 시 동일 사용자만 가능.
- **Validation**: `title` 필수, 1~500자. `content` 필수, 1~10000자. `authorId` 필수, 1 이상 양수.

**Response JSON** (201 Created)
```json
{
  "id": 1,
  "title": "제목 예시",
  "content": "본문 내용 예시",
  "createdAt": "2025-03-10T12:00:00",
  "authorId": 1
}
```

**Error Response JSON** (400 Bad Request – validation)
```json
{
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "title",
      "message": "title is required"
    },
    {
      "field": "content",
      "message": "content must be between 1 and 10000 characters"
    }
  ]
}
```
- `title`: 필수, 1~500자. `content`: 필수, 1~10000자. `authorId`: 필수, 1 이상.

**Error Response JSON** (401 Unauthorized – 인증되지 않은 경우, 현재는 permitAll로 401 없음)
- 현재 설정: `/api/posts` 는 인증 없이 호출 가능.

---

### 게시글 목록 조회

**Endpoint**  
`GET /api/posts`

**HTTP Method**  
`GET`

**Request**  
- Query parameter 없음 (본문 없음)

**Response JSON** (200 OK)
```json
[
  {
    "id": 2,
    "title": "최신 글",
    "content": "가장 최근 내용",
    "createdAt": "2025-03-10T14:00:00",
    "authorId": 1
  },
  {
    "id": 1,
    "title": "제목 예시",
    "content": "본문 내용 예시",
    "createdAt": "2025-03-10T12:00:00",
    "authorId": 1
  }
]
```
- 최신순 정렬(createdAt 내림차순).

**Error Response**
- 목록 조회는 별도 validation 없음. 4xx/5xx 시 서버 기본 에러 형식.

---

### 게시글 상세 조회

**Endpoint**  
`GET /api/posts/{id}`

**HTTP Method**  
`GET`

**Path Variable**  
- `id` – 게시글 ID (Long, 1 이상). 0 또는 음수 시 400 Bad Request.

**Request**  
- 본문 없음

**Response JSON** (200 OK)
```json
{
  "id": 1,
  "title": "제목 예시",
  "content": "본문 내용 예시",
  "createdAt": "2025-03-10T12:00:00",
  "authorId": 1
}
```

**Error Response** (404 Not Found)
- 존재하지 않는 `id`인 경우 404, 본문은 서버 기본 형식.

---

### 게시글 수정

**Endpoint**  
`PUT /api/posts/{id}`

**HTTP Method**  
`PUT`

**Path Variable**  
- `id` – 게시글 ID (Long, 1 이상). 0 또는 음수 시 400 Bad Request.

**Request Header**  
- `X-Author-Id`: 현재 사용자(작성자) ID (Long, 필수). 작성자와 일치해야 수정 가능.

**Request JSON**
```json
{
  "title": "수정된 제목",
  "content": "수정된 본문 내용"
}
```
- 수정 시 본문에 `authorId` 없음. 검증: title 1~500자, content 1~10000자.

**Response JSON** (200 OK)
```json
{
  "id": 1,
  "title": "수정된 제목",
  "content": "수정된 본문 내용",
  "createdAt": "2025-03-10T12:00:00",
  "authorId": 1
}
```
- `createdAt`은 변경되지 않음.

**Error Response** (400 Bad Request)
- `title` 또는 `content` 누락/빈 값/길이 위반 시 validation 오류. 형식은 등록과 동일 (`error`, `message`, `errors` 배열). 규칙: title 1~500자, content 1~10000자.

**Error Response** (403 Forbidden)
- `X-Author-Id` 헤더가 없거나, 게시글의 작성자(`authorId`)와 일치하지 않을 때.
```json
{
  "error": "Forbidden",
  "message": "작성자만 수정할 수 있습니다."
}
```

**Error Response** (404 Not Found)
- 존재하지 않는 `id`인 경우 404.

---

### 게시글 삭제

**Endpoint**  
`DELETE /api/posts/{id}`

**HTTP Method**  
`DELETE`

**Path Variable**  
- `id` – 게시글 ID (Long, 1 이상). 0 또는 음수 시 400 Bad Request.

**Request Header**  
- `X-Author-Id`: 현재 사용자(작성자) ID (Long, 필수). 작성자와 일치해야 삭제 가능.

**Request**  
- 본문 없음

**Response** (204 No Content)
- 성공 시 본문 없음.

**Error Response** (403 Forbidden)
- `X-Author-Id` 헤더가 없거나, 게시글의 작성자(`authorId`)와 일치하지 않을 때.
```json
{
  "error": "Forbidden",
  "message": "작성자만 삭제할 수 있습니다."
}
```

**Error Response** (404 Not Found)
- 존재하지 않는 `id`인 경우 404.

---

## Files created or modified

- **작성자만 수정/삭제 가능**: 게시글에 `authorId` 추가. 수정(PUT)·삭제(DELETE) 시 `X-Author-Id` 헤더로 현재 사용자 전달, 서버에서 `authorId`와 일치할 때만 허용. 불일치 또는 헤더 없음 시 403.
- `post/domain/Post.java` – 게시글 엔티티, `authorId` 추가, `update(title, content)` 추가
- `post/infrastructure/PostRepository.java` – JPA Repository, `findAllByOrderByCreatedAtDesc()` 추가
- `post/application/CreatePostService.java` – 등록 UseCase (authorId 전달)
- `post/application/GetPostListService.java` – 목록 조회 UseCase (최신순)
- `post/application/GetPostService.java` – 상세 조회 UseCase
- `post/application/UpdatePostService.java` – 수정 UseCase (작성자 검증)
- `post/application/DeletePostService.java` – 삭제 UseCase (작성자 검증)
- `post/presentation/PostController.java` – POST, GET 목록, GET /{id}, PUT /{id}, DELETE /{id} (path variable id @Min(1), PUT은 UpdatePostRequest 사용)
- `post/presentation/CreatePostRequest.java` – 등록 요청 DTO (title, content, authorId 검증)
- `post/presentation/UpdatePostRequest.java` – 수정 요청 DTO (title, content 검증)
- `post/presentation/CreatePostResponse.java` – 응답 DTO (`authorId` 포함)
- `global/security/SecurityConfig.java` – /api/posts 허용
- `global/exception/ForbiddenException.java` – 403 예외
- `global/exception/GlobalExceptionHandler.java` – MethodArgumentNotValidException·ConstraintViolationException → 400, ForbiddenException → 403

## Verification steps

1. 애플리케이션 실행: `./gradlew bootRun` (또는 IDE에서 `BoardPromptApplication` 실행)
2. 요청 예시:
   ```bash
   curl -X POST http://localhost:8080/api/posts \
     -H "Content-Type: application/json" \
     -d "{\"title\":\"첫 글\",\"content\":\"내용\",\"authorId\":1}"
   ```
3. 201 응답과 함께 `id`, `title`, `content`, `createdAt`, `authorId` 포함된 JSON 확인
4. `title`, `content`, `authorId` 중 누락 시 400 응답 확인

**목록 조회**
5. `GET http://localhost:8080/api/posts` 호출 시 200과 함께 게시글 배열(최신순) 확인

**상세 조회**
6. `GET http://localhost:8080/api/posts/1` 호출 시 200과 단일 게시글 JSON 확인
7. `GET http://localhost:8080/api/posts/99999`(존재하지 않는 id) 호출 시 404 확인

**수정**
8. `PUT http://localhost:8080/api/posts/1` + Header `X-Author-Id: 1` + body `{"title":"수정제목","content":"수정내용"}` → 200과 수정된 게시글 JSON 확인
9. 존재하지 않는 id로 PUT 시 404. 다른 사용자(X-Author-Id: 2)로 수정 시 403 확인.

**삭제**
10. `DELETE http://localhost:8080/api/posts/1` + Header `X-Author-Id: 1` → 204 No Content 확인
11. 존재하지 않는 id로 DELETE 시 404. 다른 사용자로 삭제 시 403 확인.

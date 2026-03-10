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
  "content": "본문 내용 예시"
}
```

**Response JSON** (201 Created)
```json
{
  "id": 1,
  "title": "제목 예시",
  "content": "본문 내용 예시",
  "createdAt": "2025-03-10T12:00:00"
}
```

**Error Response JSON** (400 Bad Request – validation)
```json
{
  "timestamp": "2025-03-10T12:00:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "errors": [
    {
      "field": "title",
      "message": "title is required"
    }
  ]
}
```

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
    "createdAt": "2025-03-10T14:00:00"
  },
  {
    "id": 1,
    "title": "제목 예시",
    "content": "본문 내용 예시",
    "createdAt": "2025-03-10T12:00:00"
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
- `id` – 게시글 ID (Long)

**Request**  
- 본문 없음

**Response JSON** (200 OK)
```json
{
  "id": 1,
  "title": "제목 예시",
  "content": "본문 내용 예시",
  "createdAt": "2025-03-10T12:00:00"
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
- `id` – 게시글 ID (Long)

**Request JSON**
```json
{
  "title": "수정된 제목",
  "content": "수정된 본문 내용"
}
```

**Response JSON** (200 OK)
```json
{
  "id": 1,
  "title": "수정된 제목",
  "content": "수정된 본문 내용",
  "createdAt": "2025-03-10T12:00:00"
}
```
- `createdAt`은 변경되지 않음.

**Error Response** (400 Bad Request)
- `title` 또는 `content` 누락/빈 값 시 validation 오류 (등록과 동일 형식).

**Error Response** (404 Not Found)
- 존재하지 않는 `id`인 경우 404.

---

### 게시글 삭제

**Endpoint**  
`DELETE /api/posts/{id}`

**HTTP Method**  
`DELETE`

**Path Variable**  
- `id` – 게시글 ID (Long)

**Request**  
- 본문 없음

**Response** (204 No Content)
- 성공 시 본문 없음.

**Error Response** (404 Not Found)
- 존재하지 않는 `id`인 경우 404.

---

## Files created or modified

- `post/domain/Post.java` – 게시글 엔티티, `update(title, content)` 추가
- `post/infrastructure/PostRepository.java` – JPA Repository, `findAllByOrderByCreatedAtDesc()` 추가
- `post/application/CreatePostService.java` – 등록 UseCase
- `post/application/GetPostListService.java` – 목록 조회 UseCase (최신순)
- `post/application/GetPostService.java` – 상세 조회 UseCase
- `post/application/UpdatePostService.java` – 수정 UseCase
- `post/application/DeletePostService.java` – 삭제 UseCase
- `post/presentation/PostController.java` – POST, GET 목록, GET /{id}, PUT /{id}, DELETE /{id}
- `post/presentation/CreatePostRequest.java` – 요청 DTO
- `post/presentation/CreatePostResponse.java` – 응답 DTO (등록·목록 공용)
- `global/security/SecurityConfig.java` – /api/posts 허용

## Verification steps

1. 애플리케이션 실행: `./gradlew bootRun` (또는 IDE에서 `BoardPromptApplication` 실행)
2. 요청 예시:
   ```bash
   curl -X POST http://localhost:8080/api/posts \
     -H "Content-Type: application/json" \
     -d "{\"title\":\"첫 글\",\"content\":\"내용\"}"
   ```
3. 201 응답과 함께 `id`, `title`, `content`, `createdAt` 포함된 JSON 확인
4. `title` 또는 `content` 없이 요청 시 400 응답 확인

**목록 조회**
5. `GET http://localhost:8080/api/posts` 호출 시 200과 함께 게시글 배열(최신순) 확인

**상세 조회**
6. `GET http://localhost:8080/api/posts/1` 호출 시 200과 단일 게시글 JSON 확인
7. `GET http://localhost:8080/api/posts/99999`(존재하지 않는 id) 호출 시 404 확인

**수정**
8. `PUT http://localhost:8080/api/posts/1` + body `{"title":"수정제목","content":"수정내용"}` → 200과 수정된 게시글 JSON 확인
9. 존재하지 않는 id로 PUT 시 404 확인

**삭제**
10. `DELETE http://localhost:8080/api/posts/1` → 204 No Content 확인
11. 존재하지 않는 id로 DELETE 시 404 확인

# Common prompt documentation
_Exported on 3/10/2026 at 10:31:47 GMT+9 from Cursor (2.6.13)_

---

**User**

@boardPrompt/docs/00_common-prompt.md 

---

**Cursor**


`00_common-prompt.md`는 **boardPrompt** 프로젝트용 **공통 프롬프트** 문서입니다. 기능별 프롬프트보다 먼저 보내서, AI가 항상 같은 규칙과 아키텍처 안에서 구현하도록 하는 역할을 합니다.

## 요약

| 항목 | 내용 |
|------|------|
| **프로젝트** | boardPrompt (패키지: `com.example.boardPrompt`) |
| **기술 스택** | Java 17, Spring Boot 3.5.x, Gradle, Spring Data JPA, Security, Validation, H2, Lombok |
| **아키텍처** | 레이어드 + 도메인 분리 (auth / post / global) |
| **레이어** | presentation → application → domain → infrastructure |

## 규칙 요약

- **auth**와 **post** 도메인 분리 유지  
- 컨트롤러는 얇게, 서비스는 UseCase/오케스트레이션 담당  
- 요청된 범위만 수정, 불필요한 리팩터링 금지  

## 출력 형식

- **Plan** → **Reasoning** → **Implementation** → **생성/수정 파일** → **검증 절차** → **남은 리스크/가정**  
- 기능 구현 후 **API Summary** (Endpoint, HTTP Method, Request/Response/Error JSON)를 반드시 제공해, 이후 프론트엔드 프롬프트에서 사용하도록 함.

## 사용법

- **모든 기능 프롬프트보다 먼저** 이 문서를 보내고,  
- 그 다음에 “회원가입”, “로그인”, “게시글 CRUD” 등 **구체적인 기능 요청**을 하면,  
- AI는 이 문서에 정의된 제약과 아키텍처를 지키며 해당 기능만 구현하도록 합니다.

이 문서를 **수정**하거나 **특정 섹션만 정리**하고 싶다면, 원하는 변경(예: 규칙 추가, 출력 형식 변경, API Summary 포맷 수정 등)을 구체적으로 알려주시면 됩니다.

---

**User**

@02_structured_prompts_board_service.md (70-82) 

---

**Cursor**


게시글 등록 API 구현 요청으로 이해했습니다. 공통 프롬프트와 구조화된 프롬프트를 반영해 구현합니다. 프로젝트 구조와 기존 코드를 확인 중입니다.



프로젝트에 엔트리 포인트만 있습니다. 공통 프롬프트 아키텍처에 맞춰 게시글 등록 API를 구현합니다.



게시글 등록만 구현하고, 공통 프롬프트의 레이어드 아키텍처를 따릅니다.



Plan: POST /api/posts로 title, content만 받아 등록. presentation → application → domain → infrastructure 순서로 유지하고, 등록 기능만 구현합니다.  
Reasoning: 도메인에 Post 엔티티, 인프라에 JPA Repository, application에서 트랜잭션·오케스트레이션, presentation에서 DTO·검증·매핑. Spring Security 기본 설정이므로 /api/posts 허용이 필요합니다.



Security 설정 추가: POST /api/posts 허용



결과 문서에 API 요약 작성 중입니다.



빌드로 컴파일 확인 중입니다.



Gradle 배포판 다운로드가 타임아웃되어 빌드는 로컬 네트워크 환경에서 다시 실행해 보시면 됩니다. 린트 오류는 없습니다.



구현을 마쳤습니다. **게시글 등록 API**를 공통 프롬프트 아키텍처에 맞춰 넣었고, 결과는 `docs/results/ver02_structured.md`에 정리해 두었습니다.

---

## 구현 요약

### 1. Plan
- **POST /api/posts** 로 `title`, `content`만 받아 등록
- presentation → application → domain → infrastructure 유지, **등록만** 구현

### 2. 생성된 파일

| 레이어 | 파일 |
|--------|------|
| **domain** | `post/domain/Post.java` – 엔티티 (id, title, content, createdAt) |
| **infrastructure** | `post/infrastructure/PostRepository.java` – JpaRepository |
| **application** | `post/application/CreatePostService.java` – create(title, content) |
| **presentation** | `post/presentation/PostController.java` – POST /api/posts |
| | `post/presentation/CreatePostRequest.java` – 요청 DTO (validation 포함) |
| | `post/presentation/CreatePostResponse.java` – 응답 DTO |
| **global** | `global/security/SecurityConfig.java` – `/api/posts` permitAll |

### 3. API 요약 (ver02_structured.md에 기록)

- **Endpoint:** `POST /api/posts`
- **Request:** `{ "title": "...", "content": "..." }`
- **Response (201):** `{ "id", "title", "content", "createdAt" }`
- **Error (400):** validation 실패 시 (title/content 필수 등)

### 4. 검증 방법

네트워크가 되면 프로젝트 루트에서:

```bash
cd boardPrompt
.\gradlew bootRun
```

다른 터미널에서:

```bash
curl -X POST http://localhost:8080/api/posts -H "Content-Type: application/json" -d "{\"title\":\"첫 글\",\"content\":\"내용\"}"
```

201과 함께 생성된 게시글 JSON이 오면 정상 동작입니다.  
Gradle 다운로드 타임아웃은 로컬 네트워크/방화벽 이슈일 수 있으니, 이미 Gradle이 캐시되어 있다면 IDE에서 `BoardPromptApplication`을 실행해도 됩니다.

---

**User**

@02_structured_prompts_board_service.md (90-99) 

---

**Cursor**


게시글 등록 화면을 HTML/CSS/JavaScript로 구현합니다. 문서와 API 스펙을 확인 중입니다.



API 스펙에 맞춰 게시글 등록 화면을 구현합니다. Spring Boot에서 제공할 수 있도록 `src/main/resources/static`에 두고, HTML·CSS·JS를 한 파일로 작성합니다.



구현을 마쳤습니다.

---

## 구현 요약

**요청하신 대로** HTML, CSS, JavaScript만 사용해 게시글 등록 화면을 만들었습니다.

### 파일 위치
- `boardPrompt/src/main/resources/static/create-post.html`  
  (Spring Boot 실행 시 `http://localhost:8080/create-post.html` 로 접속)

### 기능
- **필드:** `title`, `content` (제목·내용 입력)
- **API 호출:** 폼 제출 시 `POST /api/posts` 로 JSON 전송  
  `{ "title": "...", "content": "..." }`
- **성공(201):** “등록되었습니다. (id: N)” 메시지 후 폼 초기화
- **실패(400 등):** 에러 메시지 표시, 서버가 `errors` 배열을 주면 항목별로 표시

### 사용 방법
1. 백엔드 실행: `BoardPromptApplication` 또는 `.\gradlew bootRun`
2. 브라우저에서 **http://localhost:8080/create-post.html** 접속
3. 제목·내용 입력 후 “등록” 버튼 클릭

같은 오리진에서 제공되므로 CORS 설정 없이 `/api/posts` 를 호출합니다.

---

**User**

@02_structured_prompts_board_service.md (131-142) 

---

**Cursor**


게시글 목록 조회 API 구현 중. 기존 post 도메인 구조 확인 중.



목록 조회만 추가합니다. Repository에 최신순 정렬 메서드를 추가하고, application에 조회 서비스를 둔 뒤 Controller에 GET을 추가합니다.



ver02_structured.md에 GET 목록 조회 API 요약 추가 중.



Java 17이므로 `stream().toList()`로 정리합니다.



작업 반영했습니다. **게시글 목록 조회 API**만 추가했습니다.

---

## 구현 요약

### 1. Plan
- **GET /api/posts** 로 목록 반환, **최신순(createdAt 내림차순)** 정렬
- 기존 레이어 유지, 조회 기능만 추가

### 2. 수정/추가된 파일

| 레이어 | 파일 | 변경 내용 |
|--------|------|-----------|
| **infrastructure** | `PostRepository.java` | `findAllByOrderByCreatedAtDesc()` 추가 |
| **application** | `GetPostListService.java` | **신규** – 목록 조회 UseCase |
| **presentation** | `PostController.java` | `GET /api/posts` 핸들러 추가 |

목록 항목은 기존 `CreatePostResponse`를 그대로 사용했습니다 (id, title, content, createdAt).

### 3. ver02_structured.md 반영 내용

- **Endpoint:** `GET /api/posts`
- **Response (200):** `[{ "id", "title", "content", "createdAt" }, ...]` (최신순)
- Files / Verification 단락에 목록 조회 관련 설명 추가

### 4. 검증 방법

백엔드 실행 후:

```bash
curl http://localhost:8080/api/posts
```

응답이 JSON 배열이고, `createdAt` 기준 최신 글이 먼저 오면 정상 동작입니다.

---

**User**

@02_structured_prompts_board_service.md (150-157) 

---

**Cursor**


게시글 목록 화면 구현 중. API 응답 형식 확인 후 목록 페이지 추가합니다.



목록 페이지 추가 중. 등록 화면과 톤을 맞추고 GET /api/posts로 리스트를 표시합니다.



구현해 두었습니다.

---

## 구현 요약

**요청하신 대로** HTML, CSS, JavaScript만 사용해 게시글 목록 화면을 추가했습니다.

### 파일
- `boardPrompt/src/main/resources/static/list-posts.html`  
  → 실행 시 **http://localhost:8080/list-posts.html** 로 접속

### 동작
- **목록 조회 API:** 페이지 로드 시 `GET /api/posts` 호출
- **게시글 리스트 표시:** 각 항목에 **제목(title)**, **내용(content)**, **id**, **작성일(createdAt)** 표시
- **최신순:** API가 이미 최신순으로 주므로 그대로 표시
- **로딩/빈 목록/에러:** 로딩 문구, “등록된 게시글이 없습니다”, 네트워크/API 에러 메시지 처리
- **글쓰기 링크:** 상단에 `/create-post.html` 로 가는 “글쓰기” 링크

### 사용 방법
1. 백엔드 실행 후 브라우저에서 **http://localhost:8080/list-posts.html** 접속  
2. 등록한 글이 최신순으로 리스트에 나타남  
3. **글쓰기** 링크로 등록 화면 이동 가능

---

**User**

@02_structured_prompts_board_service.md (183-188) 

---

**Cursor**


게시글 상세 조회 API 구현 중. 기존 코드 확인 중입니다.



상세 조회용 application 서비스를 추가하고, Controller에 GET /api/posts/{id}를 추가한 뒤 ver02_structured.md를 갱신합니다.



ver02_structured.md에 상세 조회 API 요약 추가 중.



작업 반영했습니다. **게시글 상세 조회 API**를 추가했습니다.

---

## 구현 요약

### 1. Plan
- **GET /api/posts/{id}** 로 단일 게시글 조회
- 있으면 200 + JSON, 없으면 404

### 2. 수정/추가된 파일

| 레이어 | 파일 | 변경 내용 |
|--------|------|-----------|
| **application** | `GetPostService.java` | **신규** – `getById(Long id)` → `Optional<Post>` |
| **presentation** | `PostController.java` | `GET /api/posts/{id}` 핸들러 추가 |

- Repository는 `JpaRepository#findById` 사용, 별도 메서드 없음.
- 응답은 기존 `CreatePostResponse` 재사용 (id, title, content, createdAt).

### 3. ver02_structured.md 반영 내용

- **Endpoint:** `GET /api/posts/{id}`
- **Path variable:** `id` (게시글 ID)
- **Response (200):** 단일 게시글 JSON
- **Error (404):** 존재하지 않는 id일 때 404
- Files / Verification에 상세 조회 항목 추가

### 4. 검증 방법

```bash
# 있는 id
curl http://localhost:8080/api/posts/1

# 없는 id → 404
curl -i http://localhost:8080/api/posts/99999
```

---

**User**

@02_structured_prompts_board_service.md (196-201) 

---

**Cursor**


게시글 상세 화면 구현 중. API 스펙과 기존 목록/등록 페이지 스타일을 확인합니다.



상세 페이지를 추가하고, 목록에서 각 글로 이동할 수 있도록 링크를 넣습니다.



목록에서 상세 페이지로 이동하는 링크 추가 중.



구현 반영했습니다.

---

## 구현 요약

**요청하신 대로** HTML, CSS, JavaScript만 사용해 게시글 상세 화면을 추가했습니다.

### 파일
- **신규:** `boardPrompt/src/main/resources/static/post-detail.html`  
  → **http://localhost:8080/post-detail.html?id=1** 형태로 접속
- **수정:** `list-posts.html` – 목록에서 제목 클릭 시 상세 페이지로 이동하도록 링크 추가

### 동작
- **상세 조회 API:** 주소의 `id` 쿼리로 `GET /api/posts/{id}` 호출
- **표시:** 제목, 내용, id, 작성일(createdAt) 표시
- **목록으로:** 상단 "목록으로" 링크로 `list-posts.html` 이동
- **예외 처리**
  - `?id` 없음 → "글 번호가 없습니다" 메시지
  - 404 → "게시글을 찾을 수 없습니다" 메시지
  - 그 외 오류 → 에러 메시지 표시

### 사용 방법
1. 백엔드 실행 후 **http://localhost:8080/list-posts.html** 접속
2. 목록에서 **제목** 클릭 → `post-detail.html?id={해당 id}` 로 이동
3. 또는 직접 **http://localhost:8080/post-detail.html?id=1** 접속

---

**User**

@02_structured_prompts_board_service.md (227-232) 

---

**Cursor**


게시글 수정 API 구현 중. 기존 Post 엔티티와 Controller 확인 중입니다.



수정 API 구현: Post 엔티티에 `update` 메서드 추가, UpdatePostService 및 Controller의 PUT 핸들러 추가.



ver02_structured.md에 수정 API 요약 추가 중.



작업 반영했습니다. **게시글 수정 API**를 추가했습니다.

---

## 구현 요약

### 1. Plan
- **PUT /api/posts/{id}** 로 게시글 수정
- 요청 본문: `title`, `content` (기존 `CreatePostRequest` 재사용)
- 성공 시 200 + 수정된 게시글 JSON, 없으면 404

### 2. 수정/추가된 파일

| 레이어 | 파일 | 변경 내용 |
|--------|------|-----------|
| **domain** | `Post.java` | `update(String title, String content)` 추가 |
| **application** | `UpdatePostService.java` | **신규** – `update(id, title, content)` → `Optional<Post>` |
| **presentation** | `PostController.java` | `PUT /api/posts/{id}` 핸들러 추가 |

- 요청 DTO: `CreatePostRequest` 재사용 (title, content, validation)
- 응답 DTO: `CreatePostResponse` 재사용

### 3. ver02_structured.md 반영 내용

- **Endpoint:** `PUT /api/posts/{id}`
- **Request JSON:** `{ "title", "content" }`
- **Response (200):** 수정된 게시글 JSON (`createdAt` 유지)
- **Error:** 400 (validation), 404 (존재하지 않는 id)
- Files / Verification에 수정 API 항목 추가

### 4. 검증 방법

```bash
# 수정
curl -X PUT http://localhost:8080/api/posts/1 \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"수정 제목\",\"content\":\"수정 내용\"}"

# 없는 id → 404
curl -X PUT http://localhost:8080/api/posts/99999 \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"x\",\"content\":\"y\"}"
```

---

**User**

@02_structured_prompts_board_service.md (240-245) 

---

**Cursor**


게시글 수정 화면 구현 중. 기존 상세·등록 페이지와 API 스펙을 확인합니다.



수정 화면 추가 및 상세 페이지에 '수정' 링크 추가



구현을 마쳤습니다.

---

## 구현 요약

**요청하신 대로** HTML, CSS, JavaScript만 사용해 게시글 수정 화면을 추가했습니다.

### 생성/수정된 파일

- **신규:** `boardPrompt/src/main/resources/static/post-edit.html`  
  → **http://localhost:8080/post-edit.html?id=1** 형태로 접속
- **수정:** `post-detail.html` – 상단에 "수정" 링크 추가 (클릭 시 `post-edit.html?id={id}` 로 이동)

### 동작

- **초기 로딩:** 주소의 `id`로 `GET /api/posts/{id}` 호출 후 제목·내용을 폼에 채움
- **수정 API:** 폼 제출 시 `PUT /api/posts/{id}` 로 `{ "title", "content" }` 전송
- **성공 시:** "수정되었습니다." 메시지와 "상세보기" 링크 표시
- **예외 처리**
  - `?id` 없음 → "글 번호가 없습니다" 메시지
  - 로딩 404 → "게시글을 찾을 수 없습니다"
  - PUT 404 → "게시글을 찾을 수 없습니다"
  - PUT 400 (validation) → 에러 메시지 및 `errors` 배열 표시
- **네비게이션:** "목록으로", "상세보기" 링크 제공

### 사용 방법

1. **http://localhost:8080/list-posts.html** 에서 제목 클릭 → 상세
2. 상세 화면에서 **수정** 클릭 → 수정 화면으로 이동
3. 제목/내용 수정 후 **수정** 버튼 클릭 → 저장 후 "수정되었습니다" 및 상세보기 링크 확인
4. 또는 직접 **http://localhost:8080/post-edit.html?id=1** 로 접속해 수정 가능

---

**User**

@02_structured_prompts_board_service.md (270-275) 

---

**Cursor**


게시글 삭제 API 구현 중. 기존 Controller와 문서 확인 중입니다.



삭제 API 구현: DeletePostService 추가 및 Controller에 DELETE 핸들러 추가.



ver02_structured.md에 삭제 API 요약 추가 중.



작업 반영했습니다. **게시글 삭제 API**를 추가했습니다.

---

## 구현 요약

### 1. Plan
- **DELETE /api/posts/{id}** 로 게시글 삭제
- 성공 시 **204 No Content** (본문 없음), 없으면 **404**

### 2. 수정/추가된 파일

| 레이어 | 파일 | 변경 내용 |
|--------|------|-----------|
| **application** | `DeletePostService.java` | **신규** – `delete(Long id)` → 존재 시 삭제 후 true, 없으면 false |
| **presentation** | `PostController.java` | `DELETE /api/posts/{id}` 핸들러 추가 |

### 3. ver02_structured.md 반영 내용

- **Endpoint:** `DELETE /api/posts/{id}`
- **Path variable:** `id` (게시글 ID)
- **Response (204):** 본문 없음
- **Error (404):** 존재하지 않는 id
- Files / Verification에 삭제 API 항목 추가

### 4. 검증 방법

```bash
# 삭제 (성공 시 204)
curl -i -X DELETE http://localhost:8080/api/posts/1

# 없는 id → 404
curl -i -X DELETE http://localhost:8080/api/posts/99999
```

---

**User**

@02_structured_prompts_board_service.md (283-288) 

---

**Cursor**


게시글 삭제 기능을 프론트에 추가합니다. 상세 페이지에 삭제 버튼을 넣고, 확인 후 DELETE /api/posts/{id}를 호출하도록 구현합니다.



상세 페이지에 삭제 버튼 추가 중. 확인 후 DELETE 호출하고, 성공 시 목록으로 이동합니다.



성공 메시지 스타일 추가 및 삭제 성공 처리 정리



구현 반영했습니다.

---

## 구현 요약

**요청하신 대로** HTML, CSS, JavaScript만 사용해 게시글 삭제 기능을 넣었습니다.

### 수정된 파일
- **post-detail.html** (게시글 상세 페이지)

### 동작
- **삭제 버튼:** 상세 페이지 상단에 빨간색 "삭제" 링크 추가 (목록으로 · 수정 · 삭제).
- **삭제 API:** "삭제" 클릭 시 확인 후 `DELETE /api/posts/{id}` 호출.
- **확인:** `정말 삭제하시겠습니까?` 확인 후에만 요청 전송.
- **성공(204):** "삭제되었습니다. 목록으로 이동" 메시지와 링크 표시.
- **실패(404 등):** "게시글을 찾을 수 없습니다" 또는 에러 메시지 표시.
- **로딩:** 삭제 요청 중에는 "삭제"를 "삭제 중..."으로 바꾸고 중복 클릭 방지.

### 사용 방법
1. **http://localhost:8080/list-posts.html**에서 글 제목 클릭 → 상세.
2. 상세에서 **삭제** 클릭 → 확인 후 삭제.
3. 삭제되면 "삭제되었습니다. 목록으로 이동"에서 목록으로 이동.

---

**User**

@02_structured_prompts_board_service.md (311-313) 

---

**Cursor**


작성자만 수정·삭제 가능하도록 구현합니다. 먼저 Post·인증·보안 구조를 확인합니다.



auth 모듈이 없어, Post에 `authorId`를 두고 요청의 작성자와 일치할 때만 수정·삭제하도록 구현합니다. 403 처리를 위해 전역 예외 처리도 추가합니다.



Post에 authorId 추가 및 작성자 검증 로직 구현 중.



컨트롤러에서 작성자 검증 및 X-Author-Id 헤더 처리 추가 중.



기존 데이터 호환을 위해 `authorId`를 nullable로 변경하고, null일 때 수정/삭제를 403으로 처리합니다.



ver02_structured.md 갱신 및 프론트엔드에 authorId·X-Author-Id 반영 진행합니다.



프론트엔드에 authorId와 X-Author-Id 반영 중입니다.



상세 페이지에서 수정/삭제 링크만 숨기고, DELETE 요청에 X-Author-Id 헤더 추가합니다.



post-edit.html의 PUT 요청에 X-Author-Id 헤더 추가 중.



구현을 모두 반영했습니다. **작성자만 수정·삭제 가능**하도록 백엔드·프론트·문서를 수정했습니다.

---

## 구현 요약

### 1. Plan
- 게시글에 **작성자(authorId)** 를 두고, **수정/삭제는 작성자만** 가능하도록 제한.
- 인증 모듈이 없어 **작성자 식별**은 `authorId`(Long)와 **헤더 `X-Author-Id`** 로 처리.

### 2. 백엔드 변경

| 구분 | 내용 |
|------|------|
| **Post** | `authorId`(Long, nullable) 추가, `create(title, content, authorId)` |
| **CreatePostRequest** | `authorId`(Long, `@NotNull`) 추가 |
| **CreatePostResponse** | `authorId` 포함 |
| **CreatePostService** | `create(title, content, authorId)` |
| **UpdatePostService** | `update(id, title, content, requestAuthorId)` → 작성자 일치 시에만 수정, 아니면 `ForbiddenException` |
| **DeletePostService** | `delete(id, requestAuthorId)` → 작성자 일치 시에만 삭제, 아니면 `ForbiddenException` |
| **PostController** | PUT/DELETE 시 `X-Author-Id` 필수, 없으면 403 |
| **GlobalExceptionHandler** | `ForbiddenException` → 403 + `{ "error", "message" }` |

### 3. API 규칙 (ver02_structured.md 반영)

- **POST /api/posts**: body에 `authorId` 필수.
- **PUT /api/posts/{id}**: 헤더 `X-Author-Id` 필수, 게시글 `authorId`와 일치해야 200, 아니면 403.
- **DELETE /api/posts/{id}**: 헤더 `X-Author-Id` 필수, 일치해야 204, 아니면 403.
- 403 응답 예: `{ "error": "Forbidden", "message": "작성자만 수정할 수 있습니다." }`

### 4. 프론트엔드 변경

- **create-post.html**: **작성자 ID** 입력 추가, 등록 시 `authorId` 전송 및 `localStorage.currentAuthorId` 저장.
- **post-detail.html**: `post.authorId`와 `currentAuthorId`(localStorage) 비교 후, 일치할 때만 **수정/삭제** 링크 표시. 삭제 시 요청 헤더에 `X-Author-Id` 포함.
- **post-edit.html**: 로드한 글의 `authorId`와 `currentAuthorId` 비교 후, 일치할 때만 폼 표시(아니면 "작성자만 수정할 수 있습니다" 메시지). PUT 요청 시 헤더에 `X-Author-Id` 포함.

### 5. 사용 방법

1. **등록**: 작성자 ID(예: 1) 입력 후 등록 → 해당 값이 `currentAuthorId`로 저장됨.
2. **수정/삭제**: 목록/상세에서 **수정·삭제**는 `currentAuthorId`와 글의 `authorId`가 같을 때만 보이고, API 호출 시 자동으로 `X-Author-Id`가 붙음.
3. **다른 사용자**: 작성자 ID를 바꾸거나 다른 브라우저/시크릿에서 접속하면 수정·삭제 링크가 안 보이고, 직접 API를 호출하면 403이 반환됨.

### 6. 기존 데이터

- `author_id` 컬럼은 nullable. 기존 행은 `authorId == null`로 두고, 이런 글은 수정/삭제 시 모두 403으로 처리됨.

---

**User**

수정 삭제 버튼 조건부 표시 처리

---

**Cursor**


수정/삭제 버튼 조건부 표시 확인 중입니다.



상세 페이지 네비게이션을 정리하고, 목록 페이지에 작성자일 때만 수정/삭제 링크를 표시하도록 추가합니다.



수정 반영했습니다. 수정/삭제 버튼을 **작성자일 때만** 보이도록 조건부 표시를 정리했습니다.

---

## 변경 사항

### 1. 상세 페이지 (`post-detail.html`)
- **수정/삭제를 한 덩어리로 표시**: `목록으로` 뒤의 ` · 수정 · 삭제`를 `<span id="authorOnlyLinks">`로 감쌌습니다.
- **작성자일 때만 표시**: `post.authorId`와 `localStorage.currentAuthorId`가 같을 때만 `authorOnlyLinks`를 `display: inline`, 다르면 `display: none`으로 숨깁니다.
- 작성자가 아니면 **"목록으로"만** 보이고, 구분자 ` · ` 도 같이 숨겨져서 자연스럽게 보이도록 했습니다.

### 2. 목록 페이지 (`list-posts.html`)
- **행별 수정/삭제 링크**: 각 게시글의 `authorId`와 `currentAuthorId`가 같을 때만 해당 행에 **수정**, **삭제** 링크를 붙였습니다.
- **수정**: `/post-edit.html?id={id}` 로 이동.
- **삭제**: 클릭 시 확인 후 `X-Author-Id` 헤더를 붙여 `DELETE /api/posts/{id}` 호출, 204면 해당 행만 목록에서 제거합니다.
- 메타 영역 스타일을 위해 `.action-links`, `.action-links .delete-link` 스타일을 추가했습니다.

### 동작 요약
- **작성자** (localStorage `currentAuthorId`와 글의 `authorId` 일치): 상세·목록 모두에서 수정/삭제 노출.
- **비작성자**: 상세에서는 "목록으로"만, 목록에서는 수정/삭제 링크가 나오지 않음.

---

**User**

@02_structured_prompts_board_service.md (344-346) 

---

**Cursor**


title/content 검증 적용 여부 확인 중.



검증 규칙을 명확히 하고, 400 응답 형식을 통일하는 처리 추가 중입니다.



ver02_structured.md에 검증 규칙과 400 응답 형식 반영 중.



PUT 수정 API 문서에 검증 설명 추가 중.



작업 반영했습니다. **title / content validation**을 적용하고 문서에 반영했습니다.

---

## 구현 요약

### 1. 검증 규칙 (CreatePostRequest)

| 필드 | 규칙 | 메시지 |
|------|------|--------|
| **title** | `@NotBlank`, `@Size(min=1, max=500)` | "title is required" / "title must be between 1 and 500 characters" |
| **content** | `@NotBlank`, `@Size(min=1, max=10000)` | "content is required" / "content must be between 1 and 10000 characters" |
| **authorId** | `@NotNull` | "authorId is required" (기존 유지) |

- POST(등록), PUT(수정) 모두 동일한 DTO(`CreatePostRequest`)로 검증됩니다.

### 2. 400 응답 통일 (GlobalExceptionHandler)

- `MethodArgumentNotValidException` 처리 추가.
- 검증 실패 시 항상 아래 형식으로 400 반환:

```json
{
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    { "field": "title", "message": "title is required" },
    { "field": "content", "message": "content must be between 1 and 10000 characters" }
  ]
}
```

### 3. ver02_structured.md 수정 사항

- 등록 API: Request에 **Validation** 설명 추가 (title 1~500자, content 1~10000자, authorId 필수).
- **Error Response (400)**: 실제 응답과 맞게 `error`, `message`, `errors` 형식으로 수정하고, validation 규칙 문구 추가.
- 수정(PUT) API: 400 시 “등록과 동일 형식, title 1~500자, content 1~10000자”라고 명시.

### 4. 검증 동작

- **title** 빈 값/공백만 → "title is required", 500자 초과 → "title must be between 1 and 500 characters".
- **content** 빈 값/공백만 → "content is required", 10000자 초과 → "content must be between 1 and 10000 characters".
- **authorId** null/누락 → "authorId is required".

위와 같이 title/content(및 authorId) 검증이 적용되었고, 문서와 400 응답 형식이 맞춰져 있습니다.

---

**User**

입력값 validation 추가

---

**Cursor**


입력값 검증을 추가하는 중입니다. 요청 DTO·경로 변수·전역 예외 처리를 확인합니다.



등록용·수정용 DTO 분리, authorId·path variable 검증 추가, ConstraintViolationException 처리 추가.



path variable 검증 실패 시 400을 반환하도록 `ConstraintViolationException` 처리 추가 중.



문서에 검증 규칙 추가 중.



입력값 검증을 추가·정리했습니다.

---

## 구현 요약

### 1. 요청 DTO 검증

**CreatePostRequest (등록)**  
- `title`: `@NotBlank`, `@Size(min=1, max=500)`  
- `content`: `@NotBlank`, `@Size(min=1, max=10000)`  
- `authorId`: `@NotNull`, `@Min(1)` (1 이상만 허용)

**UpdatePostRequest (수정, 신규)**  
- PUT 본문용 DTO (수정 시 `authorId` 미포함)  
- `title`: `@NotBlank`, `@Size(min=1, max=500)`  
- `content`: `@NotBlank`, `@Size(min=1, max=10000)`  

- Controller의 PUT은 `UpdatePostRequest` 사용으로 변경했습니다.

### 2. Path Variable 검증

- `GET /api/posts/{id}`, `PUT /api/posts/{id}`, `DELETE /api/posts/{id}`의 `id`에 `@Min(value = 1, message = "id must be positive")` 적용.
- 컨트롤러에 `@Validated` 추가해 path variable 검증이 동작하도록 했습니다.
- `id`가 0 이하이면 400 Bad Request.

### 3. 전역 예외 처리

- **ConstraintViolationException** 처리 추가 (path variable 등 `@Validated` 위반 시).
- 응답 형식: `{ "error": "Bad Request", "message": "Validation failed", "errors": [ { "field": "id", "message": "id must be positive" } ] }`.

### 4. 문서 반영 (ver02_structured.md)

- `authorId`: 필수, 1 이상.
- Path variable `id`: Long, 1 이상. 0 또는 음수면 400.
- PUT 요청: 본문에 `authorId` 없음, title/content 검증만 명시.
- Files: `UpdatePostRequest`, `GlobalExceptionHandler`의 validation 처리 내용 반영.

### 5. 검증 정리

| 입력           | 규칙              | 위반 시 |
|----------------|-------------------|--------|
| title          | 필수, 1~500자     | 400    |
| content        | 필수, 1~10000자   | 400    |
| authorId (POST)| 필수, 1 이상      | 400    |
| id (path)      | 1 이상            | 400    |

---

**User**

JUnit 테스트 작성

---

**Cursor**


JUnit 테스트 작성: 기존 구조와 테스트 설정 확인 중.



도메인·서비스·컨트롤러용 JUnit 테스트 작성 중입니다.



PostController MockMvc 테스트 작성 중.



테스트 실행 중입니다.



테스트는 추가된 상태입니다. `@MockBean` deprecation 경고는 Spring Boot 최신 버전에서 나오는 것으로, 동작에는 문제 없습니다.



컨트롤러 테스트가 Security 설정에 영향받지 않도록 필터 비활성화 추가 중.



JUnit 테스트 작성을 마쳤습니다.

---

## 추가된 테스트 요약

### 1. 도메인 단위 테스트
- **`post/domain/PostTest.java`**
  - `create()`: 생성 시 title, content, authorId, createdAt 설정 확인
  - `update()`: update 후 title, content 변경 확인

### 2. Application 서비스 단위 테스트 (Mockito)
- **`CreatePostServiceTest`**: create 시 repository.save 호출 및 반환값 검증
- **`GetPostServiceTest`**: getById 존재 시 Post 반환, 없을 시 empty 반환
- **`GetPostListServiceTest`**: getList 최신순 목록 반환
- **`UpdatePostServiceTest`**: 작성자일 때 200, 없으면 empty, 타인일 때 `ForbiddenException`
- **`DeletePostServiceTest`**: 작성자일 때 true 및 delete 호출, 없으면 false, 타인일 때 `ForbiddenException`

### 3. 컨트롤러 테스트 (`PostControllerTest`)
- **@WebMvcTest(PostController.class)** + **@Import(GlobalExceptionHandler.class)**  
  - Validation 실패 시 우리가 정의한 400 형식이 나오도록 처리
- **POST /api/posts**: 201 + 본문 검증, validation 실패 시 400
- **GET /api/posts**: 200 + 목록
- **GET /api/posts/{id}**: 존재 시 200, 없으면 404, id ≤ 0 이면 400
- **PUT /api/posts/{id}**: X-Author-Id 없으면 403, 있으면 200
- **DELETE /api/posts/{id}**: X-Author-Id 없으면 403, 있으면 204

모든 컨트롤러 요청에 **@WithMockUser** 적용해 인증된 사용자로 호출되도록 했습니다.

### 실행 방법
```bash
cd boardPrompt
.\gradlew test
```

`@MockBean` deprecation 경고는 Spring Boot 3.x에서 나오는 것으로, 현재는 그대로 사용해도 됩니다. 테스트가 실패하면 해당 테스트 이름과 실패 메시지를 알려주시면 됩니다.

---

**User**

화면 동작 테스트 방법 정리

---

**Cursor**


화면 동작 테스트 방법 문서 작성 중입니다.



`boardPrompt/docs/화면_동작_테스트_방법.md` 파일로 정리해 두었습니다.

---

## 문서 구성 요약

### 1. 사전 준비
- 백엔드 실행 (`BoardPromptApplication` 또는 `.\gradlew bootRun`)
- 브라우저 + 개발자 도구 Network 탭
- 작성자 ID 개념 및 `localStorage.currentAuthorId` 설명

### 2. 화면별 URL
- 등록: `/create-post.html`
- 목록: `/list-posts.html`
- 상세: `/post-detail.html?id=1`
- 수정: `/post-edit.html?id=1`

### 3. 시나리오별 수동 테스트
- **등록**: 입력 → 등록 → 성공 메시지·폼 초기화·POST 201 확인
- **목록**: 최신순 표시, 제목 클릭 → 상세, 작성자일 때만 수정/삭제 링크
- **상세**: 본문 표시, 수정/삭제(작성자만), 삭제 확인 후 204·메시지
- **수정**: 폼 로드 → 수정 → 성공 메시지, 비작성자 접근 시 안내 메시지

각 단계에서 확인할 점과 실패 케이스(400, 404, `?id` 없음 등), Network 탭으로 볼 API 요청도 적어 두었습니다.

### 4. 작성자/비작성자 검증
- 목록·상세·수정 화면에서 작성자일 때만 수정/삭제 노출
- 비작성자일 때 수정 페이지 접근 시 "작성자만 수정할 수 있습니다." 표시
- 비작성자로 테스트하는 방법(시크릿 창, 다른 작성자 ID) 안내

### 5. 검증 포인트 요약
- 등록·목록·상세·수정별로 확인할 항목을 표로 정리

### 6. 자동화 옵션
- Playwright/Cypress 등 E2E 도구로 같은 시나리오 자동화 가능하다는 설명
- API 검증은 기존 `PostControllerTest` 참고
- 이 문서를 수동 테스트 체크리스트로 사용하라는 안내

필요하면 특정 섹션만 더 세분화하거나, 체크리스트용 표를 추가할 수 있습니다.


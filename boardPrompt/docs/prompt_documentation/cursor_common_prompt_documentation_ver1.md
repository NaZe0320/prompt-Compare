# Common prompt documentation
_Exported on 3/10/2026 at 09:55:06 GMT+9 from Cursor (2.6.13)_

---

**User**

@boardPrompt/docs/00_common-prompt.md:1-219 

---

**Cursor**


`00_common-prompt.md` 내용을 확인했습니다. 이 문서는 **boardPrompt** 프로젝트의 공통 프롬프트로, 다음을 정의하고 있습니다.

- **프로젝트 개요**: 이름, 패키지, 진입점  
- **기술 스택**: Java 17, Spring Boot 3.5.x, Gradle, JPA, Security, Validation, H2, Lombok  
- **아키텍처**: auth / post 도메인 분리, presentation → application → domain → infrastructure 레이어  
- **아키텍처 규칙**: 도메인 분리, 레이어 준수, 얇은 컨트롤러, 서비스는 유스케이스/오케스트레이션 등  
- **역할**: 시니어 Spring Boot 백엔드 엔지니어  
- **개발 규칙**: 구현 전 계획·이유·변경 파일 간단 설명  
- **출력 형식**: Plan → Reasoning → Implementation → Files → Verification → Risks  
- **API 요약**: 기능 구현 후 엔드포인트·요청/응답/에러 JSON 형식으로 정리  
- **제약**: 불필요한 수정·전체 리팩터 금지, 요청된 기능만 구현  

이 문서로 무엇을 하고 싶은지 알려주시면 됩니다. 예를 들어:

- **문서 수정/보완** (예: 규칙 추가, 출력 형식 변경)  
- **특정 기능 구현** (예: 회원가입, 로그인, 게시글 CRUD)  
- **문서 검토** (일관성, 누락, 개선점 제안)  
- **다른 문서와의 연계** (예: 01_bad_prompts, 02_structured_prompts와의 관계 정리)

원하시는 작업을 구체적으로 말씀해 주세요.

---

**User**

@01_bad_prompts_board_service.md (61-62) 

---

**Cursor**


게시글 등록 기능 구현 및 API 요약을 결과 파일에 기록합니다. 프로젝트 구조와 기존 코드를 확인 중입니다.



게시글 등록 구현 중. 공통 프롬프트 아키텍처에 맞춰 post 도메인을 추가합니다.



빌드 확인 후 결과 파일에 API 요약을 작성합니다.



Gradle 다운로드가 네트워크 타임아웃으로 실패했지만, 구현과 결과 문서 작성은 완료했습니다.



작업 반영했습니다.

---

## 구현 요약

**1. 구현 내용**  
- 공통 프롬프트의 **post 도메인** 구조에 맞춰 **게시글 등록** API를 추가했습니다.
- **post/domain**: `Post` 엔티티 (id, title, content, authorName, createdAt)
- **post/infrastructure**: `PostRepository` (Spring Data JPA)
- **post/application**: `PostService` — 등록 유스케이스
- **post/presentation**: `PostController`, `CreatePostRequest`, `CreatePostResponse`
- **global/security**: `/api/**` 허용용 `SecurityConfig` (CSRF 비활성화)

**2. 생성·수정된 파일**
- `post/domain/Post.java`
- `post/infrastructure/PostRepository.java`
- `post/presentation/CreatePostRequest.java`, `CreatePostResponse.java`, `PostController.java`
- `post/application/PostService.java`
- `global/security/SecurityConfig.java`
- `docs/results/ver01_bad.md` (API 요약 작성)

**3. API 요약 위치**  
`boardPrompt/docs/results/ver01_bad.md`에 아래 내용을 넣었습니다.

- **Endpoint**: `POST /api/posts`
- **Request JSON**: `title`, `content`, `authorName`(선택)
- **Response JSON**: 201 시 `id`, `title`, `content`, `authorName`, `createdAt`
- **Error Response**: Validation 실패 시 400 예시

**4. 확인 방법**  
로컬에서 `./gradlew bootRun`으로 앱을 띄운 뒤:

```bash
curl -X POST http://localhost:8080/api/posts -H "Content-Type: application/json" -d "{\"title\":\"제목\",\"content\":\"내용\",\"authorName\":\"홍길동\"}"
```

으로 등록 API를 호출해 보시면 됩니다.  
(Gradle wrapper 다운로드가 타임아웃되어 여기서는 `compileJava` 검증만 시도했고, 실제 실행은 로컬에서 해 주셔야 합니다.)

---

**User**

@01_bad_prompts_board_service.md (69-71) 

---

**Cursor**


게시글 등록 화면을 HTML/CSS/JavaScript로 만들고, 구현한 `POST /api/posts` API에 연결합니다.



정적 리소스 폴더를 만들고 게시글 등록 화면을 추가합니다.



작업 반영했습니다.

---

## 게시글 등록 화면 요약

**파일 위치**  
`boardPrompt/src/main/resources/static/create-post.html`

**구성**
- **HTML**: 제목(필수), 내용(필수), 작성자(선택) 입력 폼
- **CSS**: 기본 레이아웃·여백·버튼·성공/에러 메시지 스타일
- **JavaScript**: 폼 제출 시 `POST /api/posts` 호출
  - 요청: `Content-Type: application/json`, body에 `title`, `content`, `authorName`
  - 성공(201): “등록되었습니다. (ID: n)” 표시 후 폼 초기화
  - 실패: 서버 에러/validation 메시지 표시

**사용 방법**  
Spring Boot 실행 후 브라우저에서  
`http://localhost:8080/create-post.html` 로 접속해 사용하면 됩니다. 같은 origin이라 `/api/posts` 호출 시 CORS 설정은 필요 없습니다.

---

**User**

@01_bad_prompts_board_service.md (93-94) 

---

**Cursor**


게시글 목록 조회 API를 추가하고, 결과를 `ver01_bad.md`에 반영합니다.



목록용 DTO·서비스·컨트롤러 추가 및 `ver01_bad.md` 업데이트 진행 중입니다.



목록을 최신순으로 정렬하는 중입니다.



작업 반영했습니다.

---

## 구현 요약

**추가·수정된 내용**

1. **post/presentation/PostListItemResponse.java**  
   목록 한 건: `id`, `title`, `authorName`, `createdAt` (본문 제외)

2. **post/application/PostService.java**  
   - `findAll()`: 전체 게시글을 **최신순(createdAt DESC)**으로 조회해 `PostListItemResponse` 리스트로 반환

3. **post/presentation/PostController.java**  
   - `GET /api/posts`: 목록 조회 엔드포인트 추가

4. **docs/results/ver01_bad.md**  
   - 게시글 목록 조회 API 경로와 response JSON 예시 추가

**ver01_bad.md에 적어 둔 API**

- **Endpoint**: `GET /api/posts`
- **Response**: `id`, `title`, `authorName`, `createdAt` 배열, 빈 목록이면 `[]`

---

**User**

@01_bad_prompts_board_service.md (100-102) 

---

**Cursor**


게시글 목록 화면을 추가하고 GET /api/posts와 연결합니다.



작업 반영했습니다.

---

## 게시글 목록 화면 요약

**파일**  
`boardPrompt/src/main/resources/static/index.html`

**구성**
- **HTML**: 제목, “글쓰기” 링크, 목록 테이블(번호, 제목, 작성자, 작성일), 에러/빈 목록 영역
- **CSS**: 테이블·버튼·에러 메시지 스타일
- **JavaScript**
  - 페이지 로드 시 `GET /api/posts` 호출
  - 응답 배열을 테이블 행으로 렌더링 (제목·작성자는 `escapeHtml`로 XSS 방지)
  - `createdAt`은 `toLocaleString('ko-KR')`로 표시
  - 빈 배열이면 “등록된 글이 없습니다.” 표시
  - 요청 실패 시 에러 메시지 표시

**사용 방법**  
Spring Boot 실행 후 `http://localhost:8080/` 또는 `http://localhost:8080/index.html` 로 접속하면 목록이 보이고, “글쓰기”로 `create-post.html`로 이동할 수 있습니다.

---

**User**

@01_bad_prompts_board_service.md (132-134)

---

**Cursor**


상세 조회 API 존재 여부 확인 후, 없으면 추가하고 상세 화면을 구현합니다.



상세 조회 API가 없어 백엔드에 추가한 뒤 상세 화면을 구현합니다.



작업 반영했습니다. 상세 조회 API가 없어 백엔드에 추가한 뒤 상세 화면을 만들고, 목록에서 상세로 넘어가도록 연결했습니다.

---

## 구현 요약

### 1. 백엔드 (상세 조회 API)
- **PostService**: `findById(Long id)` → `Optional<CreatePostResponse>` 추가
- **PostController**: `GET /api/posts/{id}` 추가, 없으면 404

### 2. 상세 화면
- **파일**: `src/main/resources/static/post-detail.html`
- **동작**:
  - URL 쿼리 `?id=번호`로 글 번호 전달
  - `GET /api/posts/{id}` 호출 후 제목·내용·작성자·작성일 표시
  - 404면 "글이 없거나 삭제되었습니다.", id 없으면 "글 번호가 없습니다." 표시
  - "목록으로" 링크로 `index.html` 이동

### 3. 목록 ↔ 상세 연결
- **index.html**: 목록의 제목을 `post-detail.html?id={id}` 링크로 변경해 클릭 시 상세로 이동

### 4. ver01_bad.md
- **게시글 상세 조회** 섹션 추가: `GET /api/posts/{id}`, 200 응답 JSON 예시, 404 설명

**사용 방법**:  
`http://localhost:8080/index.html`에서 제목 클릭 → `http://localhost:8080/post-detail.html?id=1` 등으로 상세 조회.

---

**User**

@01_bad_prompts_board_service.md (157-158) 

---

**Cursor**


게시글 수정 API를 구현하고 `ver01_bad.md`에 API 요약을 추가합니다.



작업 반영했습니다.

---

## 구현 요약

### 1. 도메인
- **Post.java**: `update(String title, String content, String authorName)` 메서드 추가

### 2. DTO
- **UpdatePostRequest.java**: `title`, `content`, `authorName` (등록과 동일, `@NotBlank` on title/content)

### 3. 서비스
- **PostService**: `update(Long id, UpdatePostRequest request)` 추가  
  - id로 조회 후 없으면 `Optional.empty()`, 있으면 수정 후 `CreatePostResponse` 반환

### 4. 컨트롤러
- **PostController**: `PUT /api/posts/{id}` 추가  
  - 200: 수정된 게시글 JSON  
  - 404: 해당 id 없음  
  - 400: Validation 실패(제목/내용 비어 있음)

### 5. ver01_bad.md
- **게시글 수정** 섹션 추가  
  - Endpoint: `PUT /api/posts/{id}`  
  - Request JSON 예시  
  - Response JSON (200) 예시  
  - 404, 400 설명

**생성·수정된 파일**
- `post/domain/Post.java` (수정)
- `post/presentation/UpdatePostRequest.java` (신규)
- `post/application/PostService.java` (수정)
- `post/presentation/PostController.java` (수정)
- `docs/results/ver01_bad.md` (수정)

---

**User**

@01_bad_prompts_board_service.md (164-166) 

---

**Cursor**


게시글 수정 화면을 추가하고 상세 화면에서 수정 페이지로 이동하는 링크를 연결합니다.



작업 반영했습니다.

---

## 구현 요약

### 1. 게시글 수정 화면 (`post-edit.html`)
- **진입**: `post-edit.html?id=글번호` (예: `post-edit.html?id=1`)
- **로딩**: `GET /api/posts/{id}`로 현재 글 조회 후 제목·내용·작성자 입력란에 채움
- **저장**: 폼 제출 시 `PUT /api/posts/{id}`로 JSON 전송
- **동작**:
  - id 없음 → "글 번호가 없습니다."
  - 404 → "글이 없거나 삭제되었습니다."
  - 저장 성공 → "수정되었습니다." 표시, 취소/상세보기 링크로 상세로 이동
  - 400(검증 실패) → 서버 에러 메시지 표시
- **취소**: 상세 페이지(`post-detail.html?id=...`)로 이동

### 2. 상세 화면에서 수정으로 이동
- **post-detail.html**: 상세 로드 후 "수정" 링크 표시
- 링크 주소: `post-edit.html?id={현재 글 id}`

**사용 흐름**: 목록 → 제목 클릭 → 상세 → "수정" 클릭 → 수정 폼에서 저장 또는 취소.

---

**User**

@01_bad_prompts_board_service.md (188-189) 

---

**Cursor**


게시글 삭제 API 구현 및 `ver01_bad.md`에 API 요약 추가 중입니다.



작업 반영했습니다.

---

## 구현 요약

### 1. 서비스
- **PostService**: `deleteById(Long id)` 추가  
  - `existsById(id)`로 존재 여부 확인 후 `deleteById(id)` 호출  
  - 있으면 삭제 후 `true`, 없으면 `false` 반환

### 2. 컨트롤러
- **PostController**: `DELETE /api/posts/{id}` 추가  
  - 삭제 성공: **204 No Content** (본문 없음)  
  - 해당 id 없음: **404 Not Found**

### 3. ver01_bad.md
- **게시글 삭제** 섹션 추가  
  - Endpoint: `DELETE /api/posts/{id}`  
  - 204: 삭제 성공 시 본문 없음  
  - 404: 존재하지 않는 id

**수정된 파일**
- `post/application/PostService.java`
- `post/presentation/PostController.java`
- `docs/results/ver01_bad.md`

---

**User**

@01_bad_prompts_board_service.md (195-197) 

---

**Cursor**


상세 화면에 삭제 버튼을 추가하고, 확인 후 DELETE /api/posts/{id}를 호출해 목록으로 이동하도록 연결합니다.



반영했습니다.

---

## 구현 요약

### 게시글 삭제 (프론트)

**수정 파일**: `post-detail.html`

**추가된 동작**
- 상세 로드 후 **「삭제」** 버튼 표시 (빨간색, 수정 버튼 옆).
- **삭제** 클릭 시:
  1. `정말 삭제하시겠습니까?` 확인 창 표시.
  2. 확인 시 `DELETE /api/posts/{id}` 호출.
  3. **204**이면 `index.html`(목록)으로 이동.
  4. **404**면 "글이 없거나 이미 삭제되었습니다." 표시.
  5. 그 외 실패 시 "삭제에 실패했습니다." 또는 에러 메시지 표시.
- 요청 중에는 삭제 버튼 비활성화.

**사용 흐름**: 목록 → 제목 클릭 → 상세 → **삭제** 클릭 → 확인 → 삭제 후 목록으로 이동.

---

**User**

@01_bad_prompts_board_service.md (218-219) 

---

**Cursor**


작성자만 수정·삭제 가능하도록 백엔드 검증을 추가하고, ver01_bad.md에 조건과 403 에러 응답 예시를 추가합니다.



인증이 없어 요청 헤더 `X-Author-Name`으로 작성자 여부를 검증합니다. 검증 실패 시 403과 에러 DTO를 반환합니다.



프론트엔드에 `X-Author-Name` 헤더 추가 및 ver01_bad.md 업데이트 진행 중입니다.



ver01_bad.md에 작성자 권한 조건과 403 에러 응답 예시 추가 중.



구현을 모두 반영했습니다.

---

## 구현 요약

### 1. 백엔드

- **global.exception.ForbiddenException**  
  권한 없음 시 사용하는 런타임 예외.
- **global.exception.ErrorResponse**  
  403 응답 본문용 DTO (`error`, `message`).
- **PostService**
  - `update(id, request, requestedBy)`: 해당 글의 `authorName`과 `requestedBy`가 다르면 `ForbiddenException("작성자만 수정할 수 있습니다.")` 발생.
  - `deleteById(id, requestedBy)`: 동일 비교 후 다르면 `ForbiddenException("작성자만 삭제할 수 있습니다.")` 발생.
- **PostController**
  - `PUT /api/posts/{id}`: `X-Author-Name` 헤더를 읽어 서비스에 전달. `ForbiddenException`이 나면 403 + `ErrorResponse` 반환.
  - `DELETE /api/posts/{id}`: 동일하게 `X-Author-Name`으로 작성자 검증, 403 시 동일 에러 본문.

### 2. 프론트엔드

- **post-edit.html**  
  상세 로드 시 저장해 둔 작성자명을, PUT 요청 시 `X-Author-Name`에 넣어 전송. 403이면 `data.message`로 에러 문구 표시.
- **post-detail.html**  
  상세 로드 시 작성자명을 삭제 버튼 클릭 시 `doDelete(id, authorName)`으로 전달. DELETE 요청 시 `X-Author-Name`에 넣어 전송. 403이면 `data.message` 표시.

### 3. ver01_bad.md

- **작성자만 수정·삭제 가능** 섹션 추가:
  - `X-Author-Name`으로 작성자 여부 판별.
  - 막히는 조건: 헤더 없음 또는 게시글 `authorName`과 불일치.
  - 403 응답 예시 JSON (수정/삭제 각각).

**동작 요약**  
수정·삭제 시 `X-Author-Name`이 해당 글의 `authorName`과 같을 때만 허용되고, 그렇지 않으면 403과 위 JSON이 반환됩니다. (현재는 로그인 없이 헤더만으로 검증하므로, 실제 서비스에서는 인증·세션 등으로 대체하는 것이 좋습니다.)

---

**User**

@01_bad_prompts_board_service.md (225-226)

---

**Cursor**


화면에서 작성자일 때만 수정/삭제 버튼을 보이게 하고, '현재 사용자'를 localStorage로 두어 비교하겠습니다.



수정 반영했습니다.

---

## 구현 요약

### 1. 목록 (index.html)
- **현재 사용자** 입력란과 **저장** 버튼 추가
- 저장 시 `localStorage.currentAuthorName`에 저장, 페이지 로드 시 입력란에 복원
- 상세/수정에서 "현재 사용자"와 글 작성자를 이 값으로 비교

### 2. 상세 (post-detail.html)
- `localStorage.currentAuthorName`과 해당 글의 `authorName`을 비교해 **작성자일 때만** 수정·삭제 버튼 표시
- 작성자가 아니면 수정 링크와 삭제 버튼 숨김
- 삭제 시 `X-Author-Name`에 `currentAuthorName`(localStorage 값) 전송

### 3. 수정 (post-edit.html)
- 글 로드 후 `localStorage.currentAuthorName`과 글의 `authorName` 비교
- **다르면** "작성자만 수정할 수 있습니다."만 보이고 폼은 숨김
- 같으면 폼 표시, 저장 시 `X-Author-Name`에 `currentAuthorName`(localStorage) 전송

**사용 방법**
1. 목록에서 **현재 사용자**에 본인 이름(예: 홍길동) 입력 후 **저장**
2. 그 이름으로 글을 쓴 경우에만 상세에서 수정/삭제 버튼이 보임
3. 다른 사람 이름으로 쓴 글은 상세에서 수정/삭제 버튼이 안 보이고, 수정 URL로 직접 들어가도 "작성자만 수정할 수 있습니다."만 표시됨

---

**User**

@01_bad_prompts_board_service.md (249-250) 

---

**Cursor**


요청값 검증을 보강하고, 검증 위치와 에러 응답 형식을 문서화합니다.



검증 어노테이션 추가 및 전역 예외 처리기 추가 중.



ver01_bad.md에 요청값 검증 섹션 추가 및 기존 에러 예시를 실제 응답 형식에 맞게 수정합니다.



문서 앞부분의 검증 에러 예시를 실제 응답 형식에 맞게 수정합니다.



작업 반영했습니다.

---

## 구현 요약

### 1. DTO 검증 추가

**CreatePostRequest**
- `title`: `@NotBlank`, `@Size(max = 200)`
- `content`: `@NotBlank`, `@Size(max = 10000)`
- `authorName`: `@Size(max = 100)` (선택)

**UpdatePostRequest**
- 위와 동일한 어노테이션 적용

### 2. 전역 예외 처리

- **GlobalExceptionHandler** (`@RestControllerAdvice`): `MethodArgumentNotValidException` 처리 → 400 + JSON
- **ValidationErrorResponse**: `timestamp`, `status`, `error`, `message`, `errors` (리스트, 각 항목 `field`, `message`)

### 3. ver01_bad.md 수정

- **요청값 검증** 섹션 추가:
  - **적용 위치**: `POST /api/posts` → `CreatePostRequest`, `PUT /api/posts/{id}` → `UpdatePostRequest`
  - **검증 내용**: 표로 정리 (필수값, 길이 제한)
  - **에러 응답 예시**:
    - 필수값 누락: `title`, `content` 등
    - 길이 초과: `"제목은 200자 이하여야 합니다"` 등
- 기존 게시글 등록/수정의 400 에러 예시를 위 형식에 맞게 통일

**생성·수정된 파일**
- `post/presentation/CreatePostRequest.java` – `@Size` 추가
- `post/presentation/UpdatePostRequest.java` – `@Size` 추가
- `global/exception/GlobalExceptionHandler.java` – 신규
- `global/exception/ValidationErrorResponse.java` – 신규
- `docs/results/ver01_bad.md` – 요청값 검증 설명 및 에러 예시 추가·통일

---

**User**

@01_bad_prompts_board_service.md (256-257) 

---

**Cursor**


게시글 등록·수정 화면에 입력값 검증(필수·길이)을 추가합니다.



setFieldError의 필드 ID 매핑 수정 중.



authorName 필드의 에러 요소 id를 authorNameError로 통일합니다.



수정 화면(post-edit.html)에 동일한 검증 추가 중.



작업 반영했습니다.

---

## 구현 요약

### 1. 게시글 등록 (create-post.html)

- **HTML**
  - 제목/내용에 `*` 필수 표시
  - `maxlength="200"`(제목), `maxlength="10000"`(내용), `maxlength="100"`(작성자)
  - 각 입력 아래에 `200자 이내` 등 안내 문구와 에러용 `<span class="field-error">` 추가
- **CSS**
  - `.field-error`: 빨간색 에러 문구
  - `.field.invalid input/textarea`: 빨간 테두리
  - `.hint`: 회색 안내 문구
- **JavaScript**
  - **검증 규칙**: 제목 필수·200자 이하, 내용 필수·10000자 이하, 작성자 100자 이하
  - **validateForm()**: 제출 전 위 규칙 검사 후 실패 필드에 에러 메시지 표시
  - **clearFieldErrors()** / **setFieldError()**: 필드별 에러 표시/제거
  - `input` 이벤트에서 에러 제거(입력 시 에러 숨김)

### 2. 게시글 수정 (post-edit.html)

- 등록과 같은 구조로 적용
  - 필드별 에러 영역, `maxlength`, `validateForm()` 호출
  - `formEl.addEventListener('input', clearFieldErrors)` 로 입력 시 에러 제거

**동작**
- 제목/내용 비우고 등록·저장 시: "제목은 필수입니다", "내용은 필수입니다" 등 필드 아래에 표시되고 제출 중단
- 길이 초과 시: "제목은 200자 이하여야 합니다" 등 표시
- 서버 검증과 동일한 조건으로, 화면에서 먼저 검증 후 API 호출

---

**User**

테스트 코드 추가해줘.

---

**Cursor**


핵심 기능에 대한 테스트 코드 추가 중입니다.



컨트롤러 테스트에서 Security 필터가 적용되면 401/403이 발생할 수 있어, 테스트에서 Security를 비활성화합니다.



Gradle 다운로드가 네트워크 타임아웃으로 실패했습니다. 테스트 코드는 추가된 상태이니, 린트만 확인하겠습니다.



테스트 코드 추가와 린트 확인까지 마쳤습니다. (Gradle은 네트워크 타임아웃으로 실행하지 못했습니다.)

---

## 추가된 테스트 요약

### 1. PostServiceTest (단위 테스트)
**경로**: `src/test/java/com/example/boardPrompt/post/application/PostServiceTest.java`

- **create**: 게시글 등록 시 `CreatePostResponse` 반환 및 `postRepository.save` 호출
- **findAll**: 목록 조회 시 `Sort` 적용 후 리스트 반환
- **findById_found / findById_notFound**: id 조회 시 존재하면 응답, 없으면 `Optional.empty()`
- **update_success**: 작성자일 때 수정 성공
- **update_notFound**: 없는 id 수정 시 `empty`
- **update_forbidden**: 작성자 아닐 때 `ForbiddenException("작성자만 수정할 수 있습니다.")`
- **deleteById_success / deleteById_notFound / deleteById_forbidden**: 삭제 성공, 404, 권한 없음(ForbiddenException)

`@ExtendWith(MockitoExtension.class)`, `@Mock` `PostRepository`, `@InjectMocks` `PostService` 사용.

---

### 2. PostControllerTest (API 테스트)
**경로**: `src/test/java/com/example/boardPrompt/post/presentation/PostControllerTest.java`

- **POST /api/posts**: 201, 응답 본문에 id/title/content/authorName
- **GET /api/posts**: 200, 배열 본문
- **GET /api/posts/{id}**: 존재 시 200, 없으면 404
- **PUT /api/posts/{id}**: `X-Author-Name` 일치 시 200, 없는 id면 404
- **DELETE /api/posts/{id}**: 작성자일 때 204, 없는 id면 404

`@WebMvcTest(PostController.class)`, `@Import(SecurityConfig.class)`, `@MockBean` `PostService`, `MockMvc`로 HTTP 요청/응답 검증.

---

### 3. PostTest (도메인 테스트)
**경로**: `src/test/java/com/example/boardPrompt/post/domain/PostTest.java`

- **create**: `Post.create()` 후 제목·내용·작성자·createdAt 설정 확인
- **update**: `update()` 후 제목·내용·작성자 변경 확인
- **update_authorNameNull**: `authorName` null 시 빈 문자열로 저장되는지 확인

---

**실행 방법** (로컬에서 Gradle 사용 가능할 때):
```bash
cd boardPrompt
.\gradlew test
```
IDE에서 해당 테스트 클래스 또는 메서드를 실행해도 됩니다.

---

**User**

필요하면 화면 동작 확인용 예시도 정리해줘.

---

**Cursor**


화면 동작 확인용 수동 테스트 예시를 정리해 `docs`에 추가합니다.



화면 동작 확인용 예시를 정리해 두었습니다.

---

## 추가된 문서

**파일**: `boardPrompt/docs/results/ver01_bad_manual_test.md`

**포함 내용**:

1. **사전 준비** – Spring Boot 실행, `http://localhost:8080/` 접속
2. **현재 사용자 설정** – 이름 입력·저장·다시 들어와도 유지되는지 확인
3. **게시글 등록** – 필수값 검증, 등록 성공, 목록 반영
4. **게시글 목록** – 테이블 표시, 빈 목록 문구, 제목 클릭 시 상세 이동
5. **게시글 상세** – 본문 표시, 작성자일 때만 수정/삭제 버튼 노출
6. **게시글 수정** – 기존 값 로딩, 검증 실패 시 메시지, 수정 후 반영, 비작성자 접근 시 메시지
7. **게시글 삭제** – 확인 창, 취소/확인, 삭제 후 목록에서 제거, 삭제된 글 URL 접근 시 처리
8. **입력값 검증** – 제목 200자, 내용 10000자, 작성자 100자 제한
9. **API 오류 시** – 400/403/404 시 화면에 표시되는 메시지
10. **한 번에 따라 하기** – 현재 사용자 설정 → 등록 → 상세 → 수정 → 삭제 → 권한 확인까지 이어지는 짧은 시나리오

각 항목은 **동작**과 **확인** 포인트를 표로 정리해 두었고, 실험 결과 비교나 수동 회귀 확인 시 그대로 따라 하면 됩니다.


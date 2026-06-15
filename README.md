# TodoServer

`Java 21` + `Spring Boot 3` + `JPA` + `Spring Security 6` + `JWT` 기반의 `Todo / 게시판 / 댓글` REST API 서버입니다.

## 프로젝트 구조

- `controller`: HTTP 요청/응답 담당
- `service`: 비즈니스 로직 담당
- `repository`: JPA 데이터 접근 담당
- `domain/entity`: 도메인 모델
- `dto`: Request/Response 분리
- `security`: JWT 인증 필터와 사용자 정보
- `config`: Security, Swagger, 초기 데이터
- `exception`: 통일된 예외 응답
- `util`: 동시성 보조 구조

## 실행 방법

1. `Java 21` 설치
2. IntelliJ IDEA에서 `Gradle` 프로젝트로 열기
3. `TodoServerApplication` 실행
4. 브라우저에서 `http://localhost:8080/` 접속하면 한글 게시판 UI가 열립니다.
5. `http://localhost:8080/swagger-ui.html`에서 API를 바로 테스트할 수 있습니다.

## 인증 정보

- `user1@test.com / password123`
- `user2@test.com / password123`
- `admin@test.com / password123`

## 핵심 설계 이유

- `DTO 분리`: Entity 직접 반환을 막고 API 계약을 안정화했습니다.
- `Lazy Loading 유지 + Fetch Join`: 기본은 지연 로딩, 조회 화면에서만 명시적으로 패치 조인해 `N+1`을 줄였습니다.
- `JWT + Stateless Security`: 세션 의존성을 제거해 REST API에 맞췄습니다.
- `AtomicInteger + ConcurrentHashMap`: 게시글 조회수의 동시성 구조를 예시로 넣었습니다.
- `Service 테스트 가능 구조`: 로직을 컨트롤러에서 분리해 Mock 기반 단위 테스트가 가능하도록 구성했습니다.

## ERD 설명

- `users` 1 - N `todos`
- `users` 1 - N `board_post`
- `board_post` 1 - N `comments`
- `users`는 Todo/게시글/댓글의 작성자 역할을 가집니다.

## API 명세

### Auth

- `POST /api/auth/signup`
- `POST /api/auth/login`

### Todo

- `POST /api/todos`
- `GET /api/todos`
- `GET /api/todos/{todoId}`
- `PUT /api/todos/{todoId}`
- `PATCH /api/todos/{todoId}/completed?completed=true`
- `DELETE /api/todos/{todoId}`

### Board Post

- `POST /api/posts`
- `GET /api/posts?page=0&size=10&title=&writer=`
- `GET /api/posts/{postId}`
- `PUT /api/posts/{postId}`
- `DELETE /api/posts/{postId}`

### Comment

- `POST /api/posts/{postId}/comments`
- `GET /api/posts/{postId}/comments`
- `DELETE /api/posts/{postId}/comments/{commentId}`

### Admin

- `DELETE /api/admin/posts/{postId}`
- `GET /api/admin/posts/{postId}/view-stats`

## 예외 응답

```json
{
  "timestamp": "2026-06-15T12:00:00",
  "status": 400,
  "message": "잘못된 요청입니다.",
  "path": "/api/todos"
}
```

## 테스트 실행

- `./gradlew test`

## 기술 선택 이유

- `Spring Security 6`: 인증/권한 처리 표준을 따르기 좋습니다.
- `JJWT`: 구현이 단순하고 토큰 생성/검증이 명확합니다.
- `H2`: 교수 시연 환경에서 설치 부담 없이 즉시 실행 가능합니다.
- `Springdoc OpenAPI`: Swagger UI로 바로 테스트할 수 있습니다.

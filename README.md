# ServletBoard
SERVLET PRACTICE

Java 17, Tomcat 10.1, PostgreSQL 16, Servlet, JSP, JSTL, JDBC로 게시글 데이터를 전달하는 실습입니다. CSS와 JavaScript 없이 기본 폼을 사용합니다.

## 실행 방법 A — Docker Compose
1. 프로젝트 최상위에 .env 파일을 만들고 DB_PASSWORD=여기에직접정한비밀번호 형식으로 한 줄을 작성합니다. 예시 문구 대신 고유한 영문과 숫자 조합을 사용하세요. 이 파일은 커밋하지 않습니다.
2. 같은 위치에서 `docker compose up --build`를 실행합니다. 빈 볼륨으로 처음 실행할 때 테이블과 실습 글 100건이 생성됩니다.
3. [게시판 열기](http://localhost:8080/ServletBoard/board/list). pgAdmin 접속은 localhost 포트 55432, DB formtest, 사용자 board_app입니다.
4. `docker compose down`으로 종료합니다. 데이터 볼륨은 유지됩니다. 기존 볼륨에는 초기화 SQL과 변경한 비밀번호가 자동 적용되지 않습니다.

## 실행 방법 B — 기존 PostgreSQL과 IntelliJ
1. 새 DB가 필요하면 postgres DB에서 `CREATE DATABASE formtest;`를 단독 실행합니다. 이미 만든 실습용 formtest가 있으면 생략합니다.
2. **formtest에 다시 연결**하고 [board.sql](db/board.sql)을 실행합니다. 이전 FormTestDB 테이블이면 내용과 조회수 열을 추가합니다. 기존 글의 내용은 빈 문자열로 시작합니다. 연습 전 필요한 데이터는 백업하세요.
3. 선택 사항으로 [seed.sql](db/seed.sql)을 실행합니다. 동일한 예시 제목은 건너뜁니다.
4. pom.xml을 Maven 프로젝트로 열고 JDK 17 이상을 선택합니다. Tomcat 실행 구성의 환경 변수에 DB_PASSWORD를 지정하세요. DB_USER 기본값은 postgres, DB_URL 기본값은 jdbc:postgresql://localhost:5432/formtest 입니다. 테이블 생성 계정과 접속 계정을 맞추세요.
5. `mvn clean package` 또는 Maven의 Lifecycle → package를 실행합니다. target/ServletBoard.war를 Tomcat 10.1의 webapps에 복사하고 서버를 시작합니다. IntelliJ에서 직접 배포하면 Application context를 /ServletBoard로 지정하세요.
6. [목록](http://localhost:8080/ServletBoard/board/list)을 엽니다. 404가 나오면 배포 이름과 포트를, 500이면 Tomcat 로그와 DB 접속 설정을 확인하세요. 두 방법을 동시에 실행하면 8080 포트가 충돌할 수 있습니다.

## 화면별 실습
|화면|동작|확인할 값|
|---|---|---|
|[목록](src/main/webapp/WEB-INF/views/list.jsp)|GET /board/list에서 제목·작성자·내용 검색, 초기화, 페이지 이동|searchType, keyword, page → count → PageDTO → findAll → boardList|
|[등록](src/main/webapp/WEB-INF/views/input.jsp)|GET /board/input에서 작성 후 POST /board/insert|title, writer, content → DTO → INSERT → 전체 목록 첫 쪽|
|[상세](src/main/webapp/WEB-INF/views/detail.jsp)|GET /board/detail로 열 때마다 조회수 증가. 삭제는 POST /board/delete로 즉시 처리|id → UPDATE RETURNING → board|
|[수정](src/main/webapp/WEB-INF/views/update.jsp)|GET /board/update는 조회수를 올리지 않음. POST /board/update 후 기존 목록으로 복귀|숨은 id로 수정 대상을 지정하고 검색 조건과 쪽 번호를 함께 전송|

[공통 입력란](src/main/webapp/WEB-INF/views/fields.jspf)의 name을 [Servlet](src/main/java/com/board/servlet/BoardServlet.java)의 getParameter와 대조하세요. 이어 [DAO](src/main/java/com/board/dao/BoardDAO.java)의 bind와 readRow에 중단점을 걸면 저장 전후의 DTO를 비교할 수 있습니다.

## 확인 순서
- 새 DB에서 작성자 조건으로 작성자1을 검색하면 20건입니다. 다음을 눌러 2쪽에서 상세 조회 후 목록으로 돌아오면 검색 조건과 2쪽이 유지됩니다.
- 내용에서 JDBC를 검색하면 50건입니다. 제목에 %와 _가 있어도 해당 문자 그대로 검색합니다.
- 공백만 입력하면 400과 함께 폼에 입력값이 남습니다. 제목 200자, 작성자 50자, 내용 10000자까지 허용합니다.
- 잘못된 번호는 400, 없는 글은 404입니다. 삭제 후 마지막 쪽이 비면 이전 쪽으로 이동합니다.
- 로그인과 작성자 권한 검사가 없는 로컬 실습용입니다. 접속자는 모든 글을 수정·삭제할 수 있으므로 인터넷에 서비스로 노출하지 마세요.

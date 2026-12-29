<%@ page pageEncoding="UTF-8" %>
<%@ include file="common.jspf" %>
<!doctype html>
<html lang="ko">
<head><title>게시글 상세</title></head>
<body>
<h2>게시글 상세</h2>
<p>이 화면을 열 때마다 조회수가 1씩 증가합니다. 삭제 버튼을 누르면 즉시 삭제됩니다.</p>
<%-- Servlet이 board라는 이름으로 전달한 DTO의 getter를 EL로 읽는다. --%>
<h3><c:out value="${board.title}"/></h3>
<p>번호 ${board.id} · 작성자 <c:out value="${board.writer}"/> · 조회수 ${board.views} · 등록일 ${board.createdAt.toLocalDate()}</p>
<pre><c:out value="${board.content}"/></pre>
<a href="${base}/list?${state}">목록</a>
<a href="${base}/update?${state}&amp;id=${board.id}">수정</a>
<form method="post" action="${base}/delete">
    <%@ include file="hidden.jspf" %>
    <button>삭제</button>
</form>
</body></html>

<%@ page pageEncoding="UTF-8" %>
<%@ include file="common.jspf" %>
<!doctype html>
<html lang="ko">
<head><title>게시글 수정</title></head>
<body>
<h2>게시글 수정</h2>
<p>${board.id}번 글의 내용을 변경합니다. 저장 후 기존 검색 결과로 돌아갑니다.</p>
<%-- GET에서 조회한 DTO를 폼에 채우고 POST에서 숨겨진 id로 수정 대상을 지정한다. --%>
<form method="post" action="${base}/update">
    <%@ include file="hidden.jspf" %>
    <%@ include file="fields.jspf" %>
    <button>수정 완료</button>
</form>
<a href="${base}/list?${state}">취소</a>
</body></html>

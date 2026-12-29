<%@ page pageEncoding="UTF-8" %>
<%@ include file="common.jspf" %>
<!doctype html>
<html lang="ko">
<head><title>게시글 등록</title></head>
<body>
<h2>게시글 등록</h2>
<p>세 항목을 모두 입력하세요. 등록하면 전체 목록 첫 쪽으로 이동합니다.</p>
<%-- POST 본문으로 제목, 작성자, 내용을 전송한다. 번호는 DB가 생성한다. --%>
<form method="post" action="${base}/insert?${state}">
    <%@ include file="fields.jspf" %>
    <button>등록</button>
    <button type="reset">입력값 되돌리기</button>
</form>
<a href="${base}/list?${state}">목록</a>
</body></html>

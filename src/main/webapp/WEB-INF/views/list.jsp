<%@ page pageEncoding="UTF-8" %>
<%@ include file="common.jspf" %>
<!doctype html>
<html lang="ko">
<head><title>게시글 목록</title></head>
<body>
<h2>게시글 목록</h2>
<p>제목, 작성자, 내용 중 하나를 선택해 검색하세요. 제목을 누르면 해당 글의 상세 화면이 열립니다.</p>
<%-- 검색 폼에는 page를 넣지 않아 새 검색은 항상 1쪽부터 시작한다. --%>
<form method="get" action="${base}/list">
    <select name="searchType" aria-label="검색 조건">
        <option value="title" ${searchType == 'title' ? 'selected' : ''}>제목</option>
        <option value="writer" ${searchType == 'writer' ? 'selected' : ''}>작성자</option>
        <option value="content" ${searchType == 'content' ? 'selected' : ''}>내용</option>
    </select>
    <input name="keyword" aria-label="검색어" maxlength="200" value="<c:out value='${keyword}'/>">
    <button>검색</button>
    <a href="${base}/list">초기화</a>
</form>
<p>총 ${paging.total}건 · ${number} / ${paging.last}쪽</p>
<table border="1">
<thead><tr><th>번호</th><th>제목</th><th>작성자</th><th>조회수</th><th>등록일</th><th>처리</th></tr></thead>
<tbody>
<%-- boardList의 DTO 한 개가 표의 한 행이 된다. --%>
<c:forEach items="${boardList}" var="board">
    <tr>
        <td>${board.id}</td>
        <td><a href="${base}/detail?${state}&amp;id=${board.id}"><c:out value="${board.title}"/></a></td>
        <td><c:out value="${board.writer}"/></td>
        <td>${board.views}</td>
        <td>${board.createdAt.toLocalDate()}</td>
        <td><a href="${base}/update?${state}&amp;id=${board.id}">수정</a></td>
    </tr>
</c:forEach>
<c:if test="${empty boardList}"><tr><td colspan="6">게시글이 없습니다.</td></tr></c:if>
</tbody>
</table>
<p>
<c:if test="${number > 1}"><a href="${base}/list?${query}&amp;page=${number-1}">이전</a></c:if>
<c:forEach begin="${paging.start}" end="${paging.end}" var="i">
    <c:choose>
        <c:when test="${i == number}"><b>[${i}]</b></c:when>
        <c:otherwise><a href="${base}/list?${query}&amp;page=${i}">${i}</a></c:otherwise>
    </c:choose>
</c:forEach>
<c:if test="${number < paging.last}"><a href="${base}/list?${query}&amp;page=${number+1}">다음</a></c:if>
</p>
<a href="${base}/input?${state}">글쓰기</a>
</body></html>

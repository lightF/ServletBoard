package com.board.servlet;

import com.board.dao.BoardDAO;
import com.board.dto.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@WebServlet("/board/*")
public class BoardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final BoardDAO dao = new BoardDAO();

    // 모든 요청에서 검색 조건을 복원한다. 사용자별 값은 서블릿 필드에 보관하지 않는다.
    private String navigation(HttpServletRequest req) {
        String type = Objects.requireNonNullElse(req.getParameter("searchType"), "title");
        String word = Objects.requireNonNullElse(req.getParameter("keyword"), "").strip();
        int page = Integer.parseInt(Objects.requireNonNullElse(req.getParameter("page"), "1"));
        if (!Set.of("title", "writer", "content").contains(type)
                || word.length() > 200 || page < 1 || word.indexOf(0) >= 0) {
            throw new IllegalArgumentException();
        }
        req.setAttribute("searchType", type);
        req.setAttribute("keyword", word);
        req.setAttribute("number", page);
        String query = "searchType=" + type + "&keyword=" + URLEncoder.encode(word, StandardCharsets.UTF_8);
        req.setAttribute("query", query);
        return query + "&page=" + page;
    }

    private long id(HttpServletRequest req) {
        long value = Long.parseLong(req.getParameter("id"));
        if (value < 1) throw new IllegalArgumentException();
        return value;
    }

    // forward는 request에 저장한 DTO와 목록을 JSP에서도 읽을 수 있게 한다.
    private void view(String name, HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + name + ".jsp").forward(req, res);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            navigation(req);
            String path = Objects.requireNonNullElse(req.getPathInfo(), "/list");
            switch (path) {
                case "/", "/list" -> list(req, res);
                case "/input" -> view("input", req, res);
                case "/detail", "/update" -> {
                    boolean detail = path.equals("/detail");
                    BoardDTO board = dao.findById(id(req), detail);
                    if (board == null) {
                        res.sendError(404);
                        return;
                    }
                    req.setAttribute("board", board);
                    view(detail ? "detail" : "update", req, res);
                }
                default -> res.sendError(404);
            }
        } catch (IllegalArgumentException e) {
            res.sendError(400);
        } catch (SQLException e) {
            log("게시판 조회 실패", e);
            res.sendError(500);
        }
    }

    // 검색 건수로 먼저 페이지 범위를 결정한 후 필요한 10건만 조회한다.
    private void list(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        String type = (String) req.getAttribute("searchType");
        String word = (String) req.getAttribute("keyword");
        PageDTO page = new PageDTO((int) req.getAttribute("number"), dao.count(type, word));
        req.setAttribute("number", page.getNumber());
        req.setAttribute("paging", page);
        req.setAttribute("boardList", dao.findAll(type, word, page));
        view("list", req, res);
    }

    private boolean valid(String value, int limit) {
        return value != null && !value.isBlank() && value.length() <= limit && value.indexOf(0) < 0;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            String query = navigation(req);
            String path = Objects.requireNonNullElse(req.getPathInfo(), "");
            int changed;
            if (path.equals("/delete")) {
                changed = dao.delete(id(req));
            } else if (path.equals("/insert") || path.equals("/update")) {
                boolean editing = path.equals("/update");
                // 폼의 name과 getParameter의 인자가 일치해야 한다.
                BoardDTO dto = new BoardDTO();
                if (editing) dto.setId(id(req));
                dto.setTitle(req.getParameter("title"));
                dto.setWriter(req.getParameter("writer"));
                dto.setContent(req.getParameter("content"));

                // 오류 시 입력값을 그대로 폼으로 돌려보낸다.
                if (!valid(dto.getTitle(), 200) || !valid(dto.getWriter(), 50)
                        || !valid(dto.getContent(), 10000)) {
                    res.setStatus(400);
                    req.setAttribute("board", dto);
                    req.setAttribute("error", "공백만 입력할 수 없습니다. 제목 200자, 작성자 50자, 내용 10000자 이내로 입력하세요.");
                    view(editing ? "update" : "input", req, res);
                    return;
                }
                changed = editing ? dao.update(dto) : dao.insert(dto);
            } else {
                res.sendError(404);
                return;
            }
            if (changed == 0) {
                res.sendError(404);
                return;
            }
            // 새 글은 전체 목록 첫 화면으로, 수정과 삭제는 기존 검색 결과로 이동한다.
            String suffix = path.equals("/insert") ? "" : "?" + query;
            res.sendRedirect(req.getContextPath() + "/board/list" + suffix);
        } catch (IllegalArgumentException e) {
            res.sendError(400);
        } catch (SQLException e) {
            log("게시글 변경 실패", e);
            res.sendError(500);
        }
    }
}

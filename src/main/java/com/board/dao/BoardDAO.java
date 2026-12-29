package com.board.dao;

import com.board.dto.*;
import com.board.util.DBConnection;
import java.sql.*;
import java.util.*;

public class BoardDAO {
    // 요청 문자열을 쿼리에 직접 붙이지 않고 허용된 열만 선택한다.
    private String filter(String type) {
        String column = switch (type) {
            case "title" -> "title";
            case "writer" -> "writer";
            case "content" -> "content";
            default -> throw new IllegalArgumentException();
        };
        return " WHERE " + column + " ILIKE ? ESCAPE '!'";
    }

    // 사용자가 입력한 %와 _도 일반 글자로 찾는다.
    private String pattern(String keyword) {
        return "%" + keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    public int count(String type, String keyword) throws SQLException {
        String sql = "SELECT count(*) FROM public.board" + filter(type);
        try (Connection conn = DBConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern(keyword));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public List<BoardDTO> findAll(String type, String keyword, PageDTO page) throws SQLException {
        String sql = "SELECT * FROM public.board" + filter(type) + " ORDER BY id DESC LIMIT ? OFFSET ?";
        List<BoardDTO> list = new ArrayList<>();
        try (Connection conn = DBConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern(keyword));
            ps.setInt(2, PageDTO.SIZE);
            ps.setInt(3, page.getOffset());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(readRow(rs));
            }
        }
        return list;
    }

    // 조회 결과 한 행을 JSP에서 사용할 객체 하나로 변환한다.
    private BoardDTO readRow(ResultSet rs) throws SQLException {
        BoardDTO dto = new BoardDTO();
        dto.setId(rs.getLong("id"));
        dto.setTitle(rs.getString("title"));
        dto.setWriter(rs.getString("writer"));
        dto.setContent(rs.getString("content"));
        dto.setViews(rs.getLong("views"));
        dto.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return dto;
    }

    // 상세 조회는 증가한 값을 같은 SQL에서 반환한다. 수정 화면은 조회만 한다.
    public BoardDTO findById(long id, boolean increase) throws SQLException {
        String sql = increase
                ? "UPDATE public.board SET views = views + 1 WHERE id = ? RETURNING *"
                : "SELECT * FROM public.board WHERE id = ?";
        try (Connection conn = DBConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? readRow(rs) : null;
            }
        }
    }

    private void bind(PreparedStatement ps, BoardDTO dto) throws SQLException {
        ps.setString(1, dto.getTitle());
        ps.setString(2, dto.getWriter());
        ps.setString(3, dto.getContent());
    }

    public int insert(BoardDTO dto) throws SQLException {
        String sql = "INSERT INTO public.board(title,writer,content) VALUES (?,?,?)";
        try (Connection conn = DBConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, dto);
            return ps.executeUpdate();
        }
    }

    public int update(BoardDTO dto) throws SQLException {
        String sql = "UPDATE public.board SET title=?,writer=?,content=? WHERE id=?";
        try (Connection conn = DBConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, dto);
            ps.setLong(4, dto.getId());
            return ps.executeUpdate();
        }
    }

    public int delete(long id) throws SQLException {
        try (Connection conn = DBConnection.open();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM public.board WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }
}

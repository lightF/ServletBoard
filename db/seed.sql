-- 선택 실행. 동일한 예시 제목이 이미 있으면 건너뛴다.
INSERT INTO public.board(title,writer,content)
SELECT '실습 게시글 ' || n, '작성자' || (n % 5 + 1),
       CASE WHEN n % 2 = 0 THEN 'Servlet' ELSE 'JDBC' END || ' 예제 ' || n
FROM generate_series(1,100) AS g(n)
WHERE NOT EXISTS (SELECT 1 FROM public.board WHERE title = '실습 게시글 ' || n);

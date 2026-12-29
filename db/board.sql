-- 기존 formtest의 게시글을 보존하면서 누락된 열만 추가한다.
BEGIN;
CREATE TABLE IF NOT EXISTS public.board (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title varchar(200) NOT NULL,
    writer varchar(50) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT current_timestamp
);
ALTER TABLE public.board
    ADD COLUMN IF NOT EXISTS content text NOT NULL DEFAULT '',
    ADD COLUMN IF NOT EXISTS views bigint NOT NULL DEFAULT 0;
ALTER TABLE public.board ALTER COLUMN title TYPE varchar(200),
                         ALTER COLUMN writer TYPE varchar(50);
COMMIT;

CREATE TABLE archives
(
    id BIGINT PRIMARY KEY,
    archive_name TEXT NOT NULL UNIQUE,
    file_names TEXT[] NOT NULL DEFAULT ARRAY[]::TEXT[],
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

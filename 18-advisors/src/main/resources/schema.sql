--
--docker run -d --name postgres-pgvector -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=ragdb -p 15432:5432 pgvector/pgvector:pg17
-- Connect to the database and run the following SQL commands to set up the schema:

CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS hstore;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS vector_store (
                                            id uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
                                            content text,
                                            metadata json,
                                            embedding vector(1536)  -- 1536 is the default embedding dimension
);

CREATE INDEX ON vector_store USING HNSW (embedding vector_cosine_ops);

CREATE TYPE message_type_enum AS ENUM ('CHAT', 'STREAM');

CREATE TABLE log_object (
                            message_id      VARCHAR(255)        NOT NULL,
                            conversation_id VARCHAR(255),
                            user_message    TEXT,
                            input_token     INTEGER,
                            output_token    INTEGER,
                            total_token     INTEGER,
                            timestamp       TIMESTAMP,
                            message_type    message_type_enum,

                            CONSTRAINT pk_log_object PRIMARY KEY (message_id)
);

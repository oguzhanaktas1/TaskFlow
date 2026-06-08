-- USERS
CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(255) NOT NULL,
    avatar_url    VARCHAR(512),
    is_active     BOOLEAN DEFAULT TRUE,
    created_at    TIMESTAMPTZ DEFAULT now(),
    updated_at    TIMESTAMPTZ DEFAULT now()
);

-- WORKSPACES
CREATE TABLE workspaces (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    slug        VARCHAR(255) UNIQUE NOT NULL,
    owner_id    BIGINT NOT NULL REFERENCES users(id),
    created_at  TIMESTAMPTZ DEFAULT now(),
    updated_at  TIMESTAMPTZ DEFAULT now()
);

-- WORKSPACE MEMBERS (M2M + rol)
CREATE TABLE workspace_members (
    id            BIGSERIAL PRIMARY KEY,
    workspace_id  BIGINT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    user_id       BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role          VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    joined_at     TIMESTAMPTZ DEFAULT now(),
    UNIQUE (workspace_id, user_id)
);

-- BOARDS
CREATE TABLE boards (
    id            BIGSERIAL PRIMARY KEY,
    workspace_id  BIGINT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    name          VARCHAR(255) NOT NULL,
    description   TEXT,
    created_at    TIMESTAMPTZ DEFAULT now(),
    updated_at    TIMESTAMPTZ DEFAULT now()
);

-- BOARD COLUMNS (kanban kolonları)
CREATE TABLE board_columns (
    id          BIGSERIAL PRIMARY KEY,
    board_id    BIGINT NOT NULL REFERENCES boards(id) ON DELETE CASCADE,
    name        VARCHAR(100) NOT NULL,
    position    INTEGER NOT NULL,
    created_at  TIMESTAMPTZ DEFAULT now()
);

-- TASKS
CREATE TABLE tasks (
    id          BIGSERIAL PRIMARY KEY,
    column_id   BIGINT NOT NULL REFERENCES board_columns(id) ON DELETE CASCADE,
    board_id    BIGINT NOT NULL REFERENCES boards(id) ON DELETE CASCADE,
    title       VARCHAR(500) NOT NULL,
    description TEXT,
    position    DOUBLE PRECISION NOT NULL,
    priority    VARCHAR(20) DEFAULT 'MEDIUM',
    due_date    TIMESTAMPTZ,
    created_by  BIGINT NOT NULL REFERENCES users(id),
    created_at  TIMESTAMPTZ DEFAULT now(),
    updated_at  TIMESTAMPTZ DEFAULT now(),
    version     BIGINT DEFAULT 0
);

-- TASK ASSIGNEES (M2M)
CREATE TABLE task_assignees (
    task_id  BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    user_id  BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    PRIMARY KEY (task_id, user_id)
);

-- COMMENTS
CREATE TABLE comments (
    id          BIGSERIAL PRIMARY KEY,
    task_id     BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    author_id   BIGINT NOT NULL REFERENCES users(id),
    content     TEXT NOT NULL,
    created_at  TIMESTAMPTZ DEFAULT now(),
    updated_at  TIMESTAMPTZ DEFAULT now()
);

-- ATTACHMENTS (metadata DB'de, binary MinIO'da)
CREATE TABLE attachments (
    id            BIGSERIAL PRIMARY KEY,
    task_id       BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    uploaded_by   BIGINT NOT NULL REFERENCES users(id),
    file_name     VARCHAR(255) NOT NULL,
    object_key    VARCHAR(512) NOT NULL,
    content_type  VARCHAR(128),
    size_bytes    BIGINT,
    created_at    TIMESTAMPTZ DEFAULT now()
);

-- LABELS
CREATE TABLE labels (
    id        BIGSERIAL PRIMARY KEY,
    board_id  BIGINT NOT NULL REFERENCES boards(id) ON DELETE CASCADE,
    name      VARCHAR(50) NOT NULL,
    color     VARCHAR(7) NOT NULL
);

CREATE TABLE task_labels (
    task_id   BIGINT REFERENCES tasks(id) ON DELETE CASCADE,
    label_id  BIGINT REFERENCES labels(id) ON DELETE CASCADE,
    PRIMARY KEY (task_id, label_id)
);

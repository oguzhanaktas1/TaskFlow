-- Notifications
CREATE TABLE notifications (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type         VARCHAR(30)   NOT NULL,
    message      TEXT          NOT NULL,
    read         BOOLEAN       NOT NULL DEFAULT FALSE,
    workspace_id BIGINT,
    board_id     BIGINT,
    task_id      BIGINT,
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_user_created ON notifications(user_id, created_at DESC);
CREATE INDEX idx_notifications_user_unread  ON notifications(user_id) WHERE read = FALSE;

-- Activity logs
CREATE TABLE activity_logs (
    id           BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT        NOT NULL,
    board_id     BIGINT,
    task_id      BIGINT,
    actor_id     BIGINT        NOT NULL,
    action       VARCHAR(80)   NOT NULL,
    metadata     JSONB,
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_activity_workspace ON activity_logs(workspace_id, created_at DESC);
CREATE INDEX idx_activity_task      ON activity_logs(task_id, created_at DESC);

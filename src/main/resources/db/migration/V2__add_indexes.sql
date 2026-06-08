CREATE INDEX idx_tasks_column      ON tasks(column_id, position);
CREATE INDEX idx_tasks_board       ON tasks(board_id);
CREATE INDEX idx_comments_task     ON comments(task_id);
CREATE INDEX idx_ws_members_user   ON workspace_members(user_id);
CREATE INDEX idx_boards_workspace  ON boards(workspace_id);
CREATE INDEX idx_columns_board     ON board_columns(board_id, position);

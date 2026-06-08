import axios from "axios";
import { useAuthStore } from "@/store/auth";
import type {
  ApiResponse,
  PageResponse,
  TokenResponse,
  User,
  Workspace,
  WorkspaceMember,
  BoardSummary,
  BoardDetail,
  ColumnResponse,
  TaskDetail,
  TaskSummary,
  Comment,
  Attachment,
  Notification,
  Priority,
  MemberRole,
} from "./types";

const http = axios.create({
  baseURL: "/api/v1",
  headers: { "Content-Type": "application/json" },
});

http.interceptors.request.use((config) => {
  const token = useAuthStore.getState().accessToken;
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

let isRefreshing = false;
let refreshQueue: Array<(token: string) => void> = [];

function drainQueue(token: string) {
  refreshQueue.forEach((cb) => cb(token));
  refreshQueue = [];
}

http.interceptors.response.use(
  (r) => r,
  async (err) => {
    const original = err.config;

    if (err.response?.status !== 401 || original._retry) {
      return Promise.reject(err);
    }

    const { refreshToken, setTokens, clear } = useAuthStore.getState();

    if (!refreshToken) {
      clear();
      if (typeof window !== "undefined") window.location.href = "/login";
      return Promise.reject(err);
    }

    if (isRefreshing) {
      return new Promise((resolve) => {
        refreshQueue.push((token) => {
          original.headers.Authorization = `Bearer ${token}`;
          resolve(http(original));
        });
      });
    }

    original._retry = true;
    isRefreshing = true;

    try {
      const { data } = await axios.post<ApiResponse<TokenResponse>>(
        "/api/v1/auth/refresh",
        { refreshToken }
      );
      const newAccess = data.data.accessToken;
      const newRefresh = data.data.refreshToken;
      setTokens(newAccess, newRefresh);
      original.headers.Authorization = `Bearer ${newAccess}`;
      drainQueue(newAccess);
      return http(original);
    } catch {
      clear();
      if (typeof window !== "undefined") window.location.href = "/login";
      return Promise.reject(err);
    } finally {
      isRefreshing = false;
    }
  }
);

function unwrap<T>(promise: Promise<{ data: ApiResponse<T> }>) {
  return promise.then((r) => r.data.data);
}

// ── Auth ──────────────────────────────────────────────────────────────────────
export const auth = {
  login: (email: string, password: string) =>
    unwrap<TokenResponse>(http.post("/auth/login", { email, password })),

  register: (email: string, password: string, fullName: string) =>
    http.post("/auth/register", { email, password, fullName }).then(() => {}),

  me: () => unwrap<User>(http.get("/auth/me")),

  logout: (refreshToken: string) =>
    http.post("/auth/logout", { refreshToken }).catch(() => {}),

  refresh: (refreshToken: string) =>
    unwrap<TokenResponse>(http.post("/auth/refresh", { refreshToken })),
};

// ── Users ─────────────────────────────────────────────────────────────────────
export const users = {
  get: (id: number) => unwrap<User>(http.get(`/users/${id}`)),
  updateMe: (data: { fullName?: string; avatarUrl?: string }) =>
    unwrap<User>(http.patch("/users/me", data)),
};

// ── Workspaces ────────────────────────────────────────────────────────────────
export const workspaces = {
  list: () => unwrap<Workspace[]>(http.get("/workspaces")),
  get: (id: number) => unwrap<Workspace>(http.get(`/workspaces/${id}`)),
  create: (name: string) => unwrap<Workspace>(http.post("/workspaces", { name })),
  update: (id: number, name: string) =>
    unwrap<Workspace>(http.patch(`/workspaces/${id}`, { name })),
  delete: (id: number) => http.delete(`/workspaces/${id}`),
  members: (id: number) =>
    unwrap<WorkspaceMember[]>(http.get(`/workspaces/${id}/members`)),
  addMember: (id: number, email: string, role: MemberRole) =>
    unwrap<WorkspaceMember>(http.post(`/workspaces/${id}/members`, { email, role })),
  updateMember: (id: number, userId: number, role: MemberRole) =>
    unwrap<WorkspaceMember>(http.patch(`/workspaces/${id}/members/${userId}`, { role })),
  removeMember: (id: number, userId: number) =>
    http.delete(`/workspaces/${id}/members/${userId}`),
};

// ── Boards ────────────────────────────────────────────────────────────────────
export const boards = {
  list: (workspaceId: number) =>
    unwrap<BoardSummary[]>(http.get(`/workspaces/${workspaceId}/boards`)),
  get: (id: number) => unwrap<BoardDetail>(http.get(`/boards/${id}`)),
  create: (workspaceId: number, name: string, description?: string) =>
    unwrap<BoardSummary>(
      http.post(`/workspaces/${workspaceId}/boards`, { name, description })
    ),
  update: (id: number, data: { name?: string; description?: string }) =>
    unwrap<BoardSummary>(http.patch(`/boards/${id}`, data)),
  delete: (id: number) => http.delete(`/boards/${id}`),
  createColumn: (boardId: number, name: string) =>
    unwrap<ColumnResponse>(http.post(`/boards/${boardId}/columns`, { name })),
  updateColumn: (
    columnId: number,
    data: { name?: string; position?: number }
  ) => unwrap<ColumnResponse>(http.patch(`/columns/${columnId}`, data)),
  deleteColumn: (columnId: number) => http.delete(`/columns/${columnId}`),
};

// ── Tasks ─────────────────────────────────────────────────────────────────────
export const tasks = {
  list: (boardId: number) =>
    unwrap<TaskSummary[]>(http.get(`/boards/${boardId}/tasks`)),
  get: (id: number) => unwrap<TaskDetail>(http.get(`/tasks/${id}`)),
  create: (
    boardId: number,
    data: {
      title: string;
      description?: string;
      columnId: number;
      priority?: Priority;
      dueDate?: string;
    }
  ) => unwrap<TaskDetail>(http.post(`/boards/${boardId}/tasks`, data)),
  update: (
    id: number,
    data: {
      title?: string;
      description?: string;
      priority?: Priority;
      dueDate?: string;
    }
  ) => unwrap<TaskDetail>(http.patch(`/tasks/${id}`, data)),
  delete: (id: number) => http.delete(`/tasks/${id}`),
  move: (
    id: number,
    data: {
      targetColumnId: number;
      beforeTaskId?: number;
      afterTaskId?: number;
    }
  ) => unwrap<TaskDetail>(http.patch(`/tasks/${id}/move`, data)),
  addAssignee: (id: number, userId: number) =>
    unwrap<TaskDetail>(http.post(`/tasks/${id}/assignees`, { userId })),
  removeAssignee: (id: number, userId: number) =>
    http.delete(`/tasks/${id}/assignees/${userId}`),
};

// ── Comments ──────────────────────────────────────────────────────────────────
export const comments = {
  list: (taskId: number) =>
    unwrap<Comment[]>(http.get(`/tasks/${taskId}/comments`)),
  create: (taskId: number, content: string) =>
    unwrap<Comment>(http.post(`/tasks/${taskId}/comments`, { content })),
  update: (id: number, content: string) =>
    unwrap<Comment>(http.patch(`/comments/${id}`, { content })),
  delete: (id: number) => http.delete(`/comments/${id}`),
};

// ── Attachments ───────────────────────────────────────────────────────────────
export const attachments = {
  list: (taskId: number) =>
    unwrap<Attachment[]>(http.get(`/tasks/${taskId}/attachments`)),
  upload: (taskId: number, file: File) => {
    const fd = new FormData();
    fd.append("file", file);
    return unwrap<Attachment>(
      http.post(`/tasks/${taskId}/attachments`, fd, {
        headers: { "Content-Type": "multipart/form-data" },
      })
    );
  },
  downloadUrl: (id: number) =>
    unwrap<{ url: string; expiresAt: string }>(
      http.get(`/attachments/${id}/download`)
    ),
  delete: (id: number) => http.delete(`/attachments/${id}`),
};

// ── Notifications ─────────────────────────────────────────────────────────────
export const notifications = {
  list: (page = 0, size = 20, unreadOnly = false) =>
    unwrap<PageResponse<Notification>>(
      http.get("/notifications", { params: { page, size, unreadOnly } })
    ),
  unreadCount: () => unwrap<number>(http.get("/notifications/unread-count")),
  markRead: (id: number) => http.patch(`/notifications/${id}/read`),
  markAllRead: () => http.patch("/notifications/read-all"),
};

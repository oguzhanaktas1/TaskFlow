export interface ApiResponse<T> {
  success: boolean;
  data: T;
  error: string | null;
  timestamp: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface User {
  id: number;
  email: string;
  fullName: string;
  avatarUrl?: string;
}

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface Workspace {
  id: number;
  name: string;
  slug: string;
  ownerId: number;
  createdAt: string;
}

export interface WorkspaceMember {
  id: number;
  userId: number;
  email: string;
  fullName: string;
  avatarUrl?: string;
  role: "OWNER" | "ADMIN" | "MEMBER";
  joinedAt: string;
}

export interface BoardSummary {
  id: number;
  name: string;
  description?: string;
  workspaceId: number;
  createdAt: string;
}

export interface ColumnResponse {
  id: number;
  name: string;
  position: number;
  boardId: number;
  createdAt: string;
}

export interface TaskAssignee {
  id: number;
  fullName: string;
  avatarUrl?: string;
}

export interface TaskSummary {
  id: number;
  title: string;
  priority: Priority;
  dueDate?: string;
  position: number;
  columnId: number;
  assignees: TaskAssignee[];
}

export interface TaskDetail {
  id: number;
  title: string;
  description?: string;
  priority: Priority;
  dueDate?: string;
  position: number;
  columnId: number;
  boardId: number;
  createdById: number;
  assignees: TaskAssignee[];
  createdAt: string;
  updatedAt: string;
  version: number;
}

export interface ColumnWithTasks extends ColumnResponse {
  tasks: TaskSummary[];
}

export interface BoardDetail {
  id: number;
  name: string;
  description?: string;
  workspaceId: number;
  createdAt: string;
  columns: ColumnWithTasks[];
}

export interface Comment {
  id: number;
  taskId: number;
  authorId: number;
  authorName: string;
  authorAvatarUrl?: string;
  content: string;
  createdAt: string;
  updatedAt: string;
}

export interface Attachment {
  id: number;
  taskId: number;
  uploadedById: number;
  uploadedByName: string;
  fileName: string;
  contentType: string;
  sizeBytes: number;
  createdAt: string;
}

export interface Notification {
  id: number;
  type: string;
  message: string;
  read: boolean;
  workspaceId?: number;
  boardId?: number;
  taskId?: number;
  createdAt: string;
}

export type Priority = "LOW" | "MEDIUM" | "HIGH" | "URGENT";
export type MemberRole = "OWNER" | "ADMIN" | "MEMBER";

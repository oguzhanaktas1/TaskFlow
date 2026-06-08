"use client";

import { useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import {
  X,
  Loader2,
  MessageSquare,
  Paperclip,
  Calendar,
  Flag,
  Trash2,
  Send,
  Download,
} from "lucide-react";
import { toast } from "sonner";
import { tasks, comments as commentsApi, attachments as attachmentsApi } from "@/lib/api";
import {
  cn,
  priorityConfig,
  formatDate,
  formatRelative,
  formatFileSize,
  getInitials,
} from "@/lib/utils";
import type { Priority } from "@/lib/types";

const PRIORITIES: Priority[] = ["LOW", "MEDIUM", "HIGH", "URGENT"];

export function TaskModal({
  taskId,
  onClose,
  onDelete,
}: {
  taskId: number;
  onClose: () => void;
  onDelete: () => void;
}) {
  const qc = useQueryClient();
  const [comment, setComment] = useState("");
  const [editTitle, setEditTitle] = useState(false);
  const [titleVal, setTitleVal] = useState("");
  const [editDesc, setEditDesc] = useState(false);
  const [descVal, setDescVal] = useState("");

  const { data: task, isLoading } = useQuery({
    queryKey: ["task", taskId],
    queryFn: () => tasks.get(taskId),
  });

  const { data: commentList } = useQuery({
    queryKey: ["comments", taskId],
    queryFn: () => commentsApi.list(taskId),
    enabled: !!task,
  });

  const { data: attachmentList } = useQuery({
    queryKey: ["attachments", taskId],
    queryFn: () => attachmentsApi.list(taskId),
    enabled: !!task,
  });

  const updateTask = useMutation({
    mutationFn: (data: Partial<{ title: string; description: string; priority: Priority; dueDate: string }>) =>
      tasks.update(taskId, data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["task", taskId] });
      qc.invalidateQueries({ queryKey: ["board"] });
    },
  });

  const addComment = useMutation({
    mutationFn: (content: string) => commentsApi.create(taskId, content),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["comments", taskId] });
      setComment("");
    },
    onError: () => toast.error("Failed to add comment"),
  });

  const deleteComment = useMutation({
    mutationFn: (id: number) => commentsApi.delete(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["comments", taskId] }),
  });

  const deleteTask = useMutation({
    mutationFn: () => tasks.delete(taskId),
    onSuccess: () => {
      toast.success("Task deleted");
      onDelete();
      onClose();
    },
  });

  const uploadFile = useMutation({
    mutationFn: (file: File) => attachmentsApi.upload(taskId, file),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["attachments", taskId] });
      toast.success("File uploaded");
    },
    onError: () => toast.error("Upload failed"),
  });

  const deleteAttachment = useMutation({
    mutationFn: (id: number) => attachmentsApi.delete(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["attachments", taskId] }),
  });

  async function handleDownload(id: number, name: string) {
    try {
      const res = await attachmentsApi.downloadUrl(id);
      const a = document.createElement("a");
      a.href = res.url;
      a.download = name;
      a.click();
    } catch {
      toast.error("Could not get download URL");
    }
  }

  if (isLoading || !task) {
    return (
      <ModalShell onClose={onClose}>
        <div className="flex items-center justify-center h-48">
          <Loader2 className="w-6 h-6 animate-spin text-violet-600" />
        </div>
      </ModalShell>
    );
  }

  return (
    <ModalShell onClose={onClose}>
      <div className="flex flex-col h-full overflow-y-auto">
        {/* Header */}
        <div className="flex items-start justify-between p-6 pb-4 border-b border-slate-100">
          <div className="flex-1 min-w-0 pr-4">
            {editTitle ? (
              <input
                autoFocus
                defaultValue={task.title}
                onChange={(e) => setTitleVal(e.target.value)}
                onBlur={() => {
                  if (titleVal && titleVal !== task.title)
                    updateTask.mutate({ title: titleVal });
                  setEditTitle(false);
                }}
                onKeyDown={(e) => { if (e.key === "Enter") (e.target as HTMLInputElement).blur(); }}
                className="w-full text-xl font-bold text-slate-900 border-b-2 border-violet-500 focus:outline-none bg-transparent pb-1"
              />
            ) : (
              <h2
                className="text-xl font-bold text-slate-900 cursor-text hover:bg-slate-50 rounded px-1 -mx-1"
                onClick={() => { setEditTitle(true); setTitleVal(task.title); }}
              >
                {task.title}
              </h2>
            )}
            <p className="text-xs text-slate-400 mt-1">
              Created {formatRelative(task.createdAt)}
            </p>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={() => deleteTask.mutate()}
              className="p-2 text-slate-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-colors"
            >
              <Trash2 className="w-4 h-4" />
            </button>
            <button
              onClick={onClose}
              className="p-2 text-slate-400 hover:text-slate-600 hover:bg-slate-100 rounded-lg transition-colors"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        <div className="flex gap-0 flex-1">
          {/* Main content */}
          <div className="flex-1 p-6 space-y-6 overflow-y-auto">
            {/* Description */}
            <div>
              <h3 className="text-xs font-semibold text-slate-500 uppercase tracking-wide mb-2">
                Description
              </h3>
              {editDesc ? (
                <textarea
                  autoFocus
                  defaultValue={task.description ?? ""}
                  onChange={(e) => setDescVal(e.target.value)}
                  onBlur={() => {
                    updateTask.mutate({ description: descVal });
                    setEditDesc(false);
                  }}
                  rows={4}
                  className="w-full text-sm text-slate-700 border border-slate-200 rounded-lg p-2 focus:outline-none focus:ring-2 focus:ring-violet-500 resize-none"
                />
              ) : (
                <p
                  className="text-sm text-slate-600 cursor-text hover:bg-slate-50 rounded p-1 -m-1 min-h-[40px]"
                  onClick={() => { setEditDesc(true); setDescVal(task.description ?? ""); }}
                >
                  {task.description || (
                    <span className="text-slate-400 italic">Click to add description…</span>
                  )}
                </p>
              )}
            </div>

            {/* Comments */}
            <div>
              <h3 className="text-xs font-semibold text-slate-500 uppercase tracking-wide mb-3 flex items-center gap-1.5">
                <MessageSquare className="w-3.5 h-3.5" />
                Comments ({commentList?.length ?? 0})
              </h3>
              <div className="space-y-3 mb-3">
                {commentList?.map((c) => (
                  <div key={c.id} className="flex gap-2.5 group">
                    <div className="w-7 h-7 rounded-full bg-violet-600 flex items-center justify-center text-[10px] font-bold text-white flex-shrink-0">
                      {getInitials(c.authorName)}
                    </div>
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center justify-between">
                        <span className="text-xs font-semibold text-slate-700">{c.authorName}</span>
                        <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                          <span className="text-[10px] text-slate-400">{formatRelative(c.createdAt)}</span>
                          <button
                            onClick={() => deleteComment.mutate(c.id)}
                            className="p-0.5 text-slate-300 hover:text-red-400"
                          >
                            <X className="w-3 h-3" />
                          </button>
                        </div>
                      </div>
                      <p className="text-xs text-slate-600 mt-0.5">{c.content}</p>
                    </div>
                  </div>
                ))}
              </div>
              <form
                onSubmit={(e) => { e.preventDefault(); if (comment.trim()) addComment.mutate(comment); }}
                className="flex gap-2"
              >
                <input
                  value={comment}
                  onChange={(e) => setComment(e.target.value)}
                  placeholder="Write a comment…"
                  className="flex-1 px-3 py-1.5 text-sm border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-violet-500"
                />
                <button
                  type="submit"
                  disabled={!comment.trim() || addComment.isPending}
                  className="p-2 bg-violet-600 hover:bg-violet-500 disabled:opacity-40 text-white rounded-lg transition-colors"
                >
                  <Send className="w-3.5 h-3.5" />
                </button>
              </form>
            </div>

            {/* Attachments */}
            <div>
              <h3 className="text-xs font-semibold text-slate-500 uppercase tracking-wide mb-3 flex items-center gap-1.5">
                <Paperclip className="w-3.5 h-3.5" />
                Attachments ({attachmentList?.length ?? 0})
              </h3>
              <div className="space-y-2 mb-2">
                {attachmentList?.map((att) => (
                  <div key={att.id} className="flex items-center justify-between p-2 bg-slate-50 rounded-lg group">
                    <div className="flex items-center gap-2 min-w-0">
                      <Paperclip className="w-3.5 h-3.5 text-slate-400 flex-shrink-0" />
                      <span className="text-xs text-slate-700 truncate">{att.fileName}</span>
                      <span className="text-[10px] text-slate-400">{formatFileSize(att.sizeBytes)}</span>
                    </div>
                    <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100">
                      <button
                        onClick={() => handleDownload(att.id, att.fileName)}
                        className="p-1 text-slate-400 hover:text-violet-600"
                      >
                        <Download className="w-3.5 h-3.5" />
                      </button>
                      <button
                        onClick={() => deleteAttachment.mutate(att.id)}
                        className="p-1 text-slate-400 hover:text-red-500"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                ))}
              </div>
              <label className="flex items-center gap-1.5 text-xs text-slate-400 hover:text-violet-600 cursor-pointer transition-colors">
                <Plus className="w-3.5 h-3.5" />
                Upload file
                <input
                  type="file"
                  className="hidden"
                  onChange={(e) => {
                    const file = e.target.files?.[0];
                    if (file) uploadFile.mutate(file);
                    e.target.value = "";
                  }}
                />
                {uploadFile.isPending && <Loader2 className="w-3 h-3 animate-spin" />}
              </label>
            </div>
          </div>

          {/* Sidebar */}
          <div className="w-44 flex-shrink-0 border-l border-slate-100 p-4 space-y-4">
            {/* Priority */}
            <div>
              <p className="text-xs font-semibold text-slate-500 uppercase tracking-wide mb-2 flex items-center gap-1">
                <Flag className="w-3 h-3" /> Priority
              </p>
              <div className="space-y-1">
                {PRIORITIES.map((p) => (
                  <button
                    key={p}
                    onClick={() => updateTask.mutate({ priority: p })}
                    className={cn(
                      "w-full text-left px-2 py-1 rounded text-xs font-medium transition-colors",
                      task.priority === p
                        ? priorityConfig[p].bg
                        : "text-slate-500 hover:bg-slate-100"
                    )}
                  >
                    {priorityConfig[p].label}
                  </button>
                ))}
              </div>
            </div>

            {/* Due date */}
            <div>
              <p className="text-xs font-semibold text-slate-500 uppercase tracking-wide mb-2 flex items-center gap-1">
                <Calendar className="w-3 h-3" /> Due date
              </p>
              <input
                type="date"
                defaultValue={task.dueDate ? task.dueDate.split("T")[0] : ""}
                onChange={(e) =>
                  updateTask.mutate({
                    dueDate: e.target.value
                      ? new Date(e.target.value).toISOString()
                      : undefined,
                  })
                }
                className="w-full text-xs border border-slate-200 rounded-lg px-2 py-1.5 focus:outline-none focus:ring-2 focus:ring-violet-500 text-slate-600"
              />
              {task.dueDate && (
                <p className="text-[10px] text-slate-400 mt-1">
                  {formatDate(task.dueDate)}
                </p>
              )}
            </div>
          </div>
        </div>
      </div>
    </ModalShell>
  );
}

function ModalShell({
  children,
  onClose,
}: {
  children: React.ReactNode;
  onClose: () => void;
}) {
  return (
    <div
      className="fixed inset-0 z-50 bg-slate-900/50 backdrop-blur-sm flex items-center justify-center p-4"
      onClick={(e) => { if (e.target === e.currentTarget) onClose(); }}
    >
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[85vh] overflow-hidden flex flex-col">
        {children}
      </div>
    </div>
  );
}

// needed for the upload label
function Plus({ className }: { className?: string }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
    </svg>
  );
}

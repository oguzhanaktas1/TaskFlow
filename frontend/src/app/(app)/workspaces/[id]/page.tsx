"use client";

import { useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { useRouter } from "next/navigation";
import { Plus, Loader2, Kanban, Trash2, ArrowLeft } from "lucide-react";
import { toast } from "sonner";
import Link from "next/link";
import { workspaces, boards } from "@/lib/api";
import { formatRelative } from "@/lib/utils";
import type { BoardSummary } from "@/lib/types";

export default function WorkspacePage({
  params,
}: {
  params: { id: string };
}) {
  const { id } = params;
  const wsId = Number(id);
  const router = useRouter();
  const qc = useQueryClient();
  const [creating, setCreating] = useState(false);
  const [newName, setNewName] = useState("");

  const { data: ws } = useQuery({
    queryKey: ["workspace", wsId],
    queryFn: () => workspaces.get(wsId),
  });

  const { data: boardList, isLoading } = useQuery({
    queryKey: ["boards", wsId],
    queryFn: () => boards.list(wsId),
  });

  const create = useMutation({
    mutationFn: (name: string) => boards.create(wsId, name),
    onSuccess: (b) => {
      qc.invalidateQueries({ queryKey: ["boards", wsId] });
      toast.success(`Board "${b.name}" created`);
      setCreating(false);
      setNewName("");
      router.push(`/boards/${b.id}`);
    },
    onError: () => toast.error("Failed to create board"),
  });

  const remove = useMutation({
    mutationFn: (id: number) => boards.delete(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["boards", wsId] });
      toast.success("Board deleted");
    },
    onError: () => toast.error("Failed to delete board"),
  });

  function handleCreate(e: React.FormEvent) {
    e.preventDefault();
    if (newName.trim()) create.mutate(newName.trim());
  }

  return (
    <div className="p-8 max-w-5xl">
      {/* Breadcrumb */}
      <Link
        href="/workspaces"
        className="flex items-center gap-1.5 text-sm text-slate-500 hover:text-slate-700 mb-6 w-fit"
      >
        <ArrowLeft className="w-3.5 h-3.5" />
        All workspaces
      </Link>

      {/* Header */}
      <div className="flex items-center justify-between mb-8">
        <div className="flex items-center gap-3">
          <div className="w-11 h-11 rounded-xl bg-violet-600 flex items-center justify-center text-white font-bold text-xl">
            {ws?.name[0].toUpperCase() ?? "…"}
          </div>
          <div>
            <h1 className="text-2xl font-bold text-slate-900">{ws?.name ?? "Loading…"}</h1>
            <p className="text-slate-500 text-sm">Boards in this workspace</p>
          </div>
        </div>
        <button
          onClick={() => setCreating(true)}
          className="flex items-center gap-2 px-4 py-2 bg-violet-600 hover:bg-violet-500 text-white text-sm font-medium rounded-lg transition-colors"
        >
          <Plus className="w-4 h-4" />
          New board
        </button>
      </div>

      {/* Create form */}
      {creating && (
        <form
          onSubmit={handleCreate}
          className="bg-white border border-slate-200 rounded-xl p-4 mb-4 flex gap-3 items-center shadow-sm"
        >
          <input
            autoFocus
            value={newName}
            onChange={(e) => setNewName(e.target.value)}
            placeholder="Board name"
            className="flex-1 px-3 py-2 text-sm border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-violet-500"
          />
          <button
            type="submit"
            disabled={create.isPending || !newName.trim()}
            className="px-4 py-2 bg-violet-600 hover:bg-violet-500 disabled:opacity-50 text-white text-sm font-medium rounded-lg flex items-center gap-1.5"
          >
            {create.isPending && <Loader2 className="w-3.5 h-3.5 animate-spin" />}
            Create
          </button>
          <button
            type="button"
            onClick={() => { setCreating(false); setNewName(""); }}
            className="px-4 py-2 text-slate-500 hover:text-slate-700 text-sm"
          >
            Cancel
          </button>
        </form>
      )}

      {/* Boards */}
      {isLoading ? (
        <div className="flex items-center justify-center py-20">
          <Loader2 className="w-6 h-6 animate-spin text-violet-600" />
        </div>
      ) : boardList?.length === 0 ? (
        <div className="text-center py-20">
          <Kanban className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <p className="text-slate-500 font-medium">No boards yet</p>
          <p className="text-slate-400 text-sm mt-1">Create your first board to start managing tasks</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {boardList?.map((board) => (
            <BoardCard
              key={board.id}
              board={board}
              onOpen={() => router.push(`/boards/${board.id}`)}
              onDelete={() => remove.mutate(board.id)}
            />
          ))}
        </div>
      )}
    </div>
  );
}

function BoardCard({
  board,
  onOpen,
  onDelete,
}: {
  board: BoardSummary;
  onOpen: () => void;
  onDelete: () => void;
}) {
  return (
    <div
      className="bg-white border border-slate-200 rounded-xl p-5 hover:shadow-md hover:border-violet-200 transition-all cursor-pointer group relative"
      onClick={onOpen}
    >
      <div className="flex items-start justify-between mb-3">
        <div className="w-9 h-9 rounded-lg bg-indigo-100 flex items-center justify-center">
          <Kanban className="w-4.5 h-4.5 text-indigo-600" />
        </div>
        <button
          onClick={(e) => { e.stopPropagation(); onDelete(); }}
          className="opacity-0 group-hover:opacity-100 p-1.5 text-slate-400 hover:text-red-500 transition-all rounded-lg hover:bg-red-50"
        >
          <Trash2 className="w-4 h-4" />
        </button>
      </div>
      <h3 className="font-semibold text-slate-900 mb-1">{board.name}</h3>
      {board.description && (
        <p className="text-xs text-slate-500 mb-2 line-clamp-2">{board.description}</p>
      )}
      <p className="text-xs text-slate-400">{formatRelative(board.createdAt)}</p>
      <div className="mt-3 text-xs text-violet-600 font-medium opacity-0 group-hover:opacity-100 transition-opacity">
        Open board →
      </div>
    </div>
  );
}

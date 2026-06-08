"use client";

import { useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { useRouter } from "next/navigation";
import { Plus, LayoutGrid, Loader2, Trash2 } from "lucide-react";
import { toast } from "sonner";
import { workspaces } from "@/lib/api";
import { formatRelative } from "@/lib/utils";
import type { Workspace } from "@/lib/types";

export default function WorkspacesPage() {
  const router = useRouter();
  const qc = useQueryClient();
  const [creating, setCreating] = useState(false);
  const [newName, setNewName] = useState("");

  const { data, isLoading } = useQuery({
    queryKey: ["workspaces"],
    queryFn: workspaces.list,
  });

  const create = useMutation({
    mutationFn: (name: string) => workspaces.create(name),
    onSuccess: (ws) => {
      qc.invalidateQueries({ queryKey: ["workspaces"] });
      toast.success(`Workspace "${ws.name}" created`);
      setCreating(false);
      setNewName("");
      router.push(`/workspaces/${ws.id}`);
    },
    onError: () => toast.error("Failed to create workspace"),
  });

  const remove = useMutation({
    mutationFn: (id: number) => workspaces.delete(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["workspaces"] });
      toast.success("Workspace deleted");
    },
    onError: () => toast.error("Failed to delete workspace"),
  });

  function handleCreate(e: React.FormEvent) {
    e.preventDefault();
    if (newName.trim()) create.mutate(newName.trim());
  }

  return (
    <div className="p-8 max-w-4xl">
      {/* Header */}
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Workspaces</h1>
          <p className="text-slate-500 text-sm mt-0.5">
            Organize your projects into workspaces
          </p>
        </div>
        <button
          onClick={() => setCreating(true)}
          className="flex items-center gap-2 px-4 py-2 bg-violet-600 hover:bg-violet-500 text-white text-sm font-medium rounded-lg transition-colors"
        >
          <Plus className="w-4 h-4" />
          New workspace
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
            placeholder="Workspace name"
            className="flex-1 px-3 py-2 text-sm border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-violet-500"
          />
          <button
            type="submit"
            disabled={create.isPending || !newName.trim()}
            className="px-4 py-2 bg-violet-600 hover:bg-violet-500 disabled:opacity-50 text-white text-sm font-medium rounded-lg transition-colors flex items-center gap-1.5"
          >
            {create.isPending && <Loader2 className="w-3.5 h-3.5 animate-spin" />}
            Create
          </button>
          <button
            type="button"
            onClick={() => { setCreating(false); setNewName(""); }}
            className="px-4 py-2 text-slate-500 hover:text-slate-700 text-sm font-medium"
          >
            Cancel
          </button>
        </form>
      )}

      {/* List */}
      {isLoading ? (
        <div className="flex items-center justify-center py-20">
          <Loader2 className="w-6 h-6 animate-spin text-violet-600" />
        </div>
      ) : data?.length === 0 ? (
        <div className="text-center py-20">
          <LayoutGrid className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <p className="text-slate-500 font-medium">No workspaces yet</p>
          <p className="text-slate-400 text-sm mt-1">
            Create your first workspace to get started
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          {data?.map((ws) => (
            <WorkspaceCard
              key={ws.id}
              workspace={ws}
              onOpen={() => router.push(`/workspaces/${ws.id}`)}
              onDelete={() => remove.mutate(ws.id)}
            />
          ))}
        </div>
      )}
    </div>
  );
}

function WorkspaceCard({
  workspace,
  onOpen,
  onDelete,
}: {
  workspace: Workspace;
  onOpen: () => void;
  onDelete: () => void;
}) {
  return (
    <div
      className="bg-white border border-slate-200 rounded-xl p-5 hover:shadow-md hover:border-violet-200 transition-all cursor-pointer group relative"
      onClick={onOpen}
    >
      <div className="flex items-start justify-between">
        <div className="w-10 h-10 rounded-xl bg-violet-600 flex items-center justify-center text-white font-bold text-lg mb-3">
          {workspace.name[0].toUpperCase()}
        </div>
        <button
          onClick={(e) => { e.stopPropagation(); onDelete(); }}
          className="opacity-0 group-hover:opacity-100 p-1.5 text-slate-400 hover:text-red-500 transition-all rounded-lg hover:bg-red-50"
        >
          <Trash2 className="w-4 h-4" />
        </button>
      </div>
      <h3 className="font-semibold text-slate-900 mb-1">{workspace.name}</h3>
      <p className="text-xs text-slate-400">
        Created {formatRelative(workspace.createdAt)}
      </p>
      <div className="mt-3 flex items-center gap-1 text-xs text-violet-600 font-medium opacity-0 group-hover:opacity-100 transition-opacity">
        Open workspace →
      </div>
    </div>
  );
}

"use client";

import { useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { DragDropContext, type DropResult } from "@hello-pangea/dnd";
import { Plus, Loader2, ArrowLeft, Settings } from "lucide-react";
import Link from "next/link";
import { toast } from "sonner";
import { boards, tasks } from "@/lib/api";
import { BoardColumn } from "@/components/board/BoardColumn";
import { TaskModal } from "@/components/board/TaskModal";
import type { BoardDetail } from "@/lib/types";

export default function BoardPage({ params }: { params: { id: string } }) {
  const { id } = params;
  const boardId = Number(id);
  const qc = useQueryClient();
  const [selectedTaskId, setSelectedTaskId] = useState<number | null>(null);
  const [addingColumn, setAddingColumn] = useState(false);
  const [newColName, setNewColName] = useState("");
  const [addTaskColId, setAddTaskColId] = useState<number | null>(null);
  const [newTaskTitle, setNewTaskTitle] = useState("");

  const { data: board, isLoading } = useQuery<BoardDetail>({
    queryKey: ["board", boardId],
    queryFn: () => boards.get(boardId),
  });

  const addColumn = useMutation({
    mutationFn: (name: string) => boards.createColumn(boardId, name),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["board", boardId] });
      setAddingColumn(false);
      setNewColName("");
    },
    onError: () => toast.error("Failed to add column"),
  });

  const renameColumn = useMutation({
    mutationFn: ({ id, name }: { id: number; name: string }) =>
      boards.updateColumn(id, { name }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["board", boardId] }),
  });

  const deleteColumn = useMutation({
    mutationFn: (id: number) => boards.deleteColumn(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["board", boardId] }),
    onError: () => toast.error("Cannot delete column with tasks"),
  });

  const addTask = useMutation({
    mutationFn: ({ title, columnId }: { title: string; columnId: number }) =>
      tasks.create(boardId, { title, columnId, priority: "MEDIUM" }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["board", boardId] });
      setAddTaskColId(null);
      setNewTaskTitle("");
    },
    onError: () => toast.error("Failed to create task"),
  });

  const moveTask = useMutation({
    mutationFn: ({
      taskId,
      targetColumnId,
      beforeTaskId,
      afterTaskId,
    }: {
      taskId: number;
      targetColumnId: number;
      beforeTaskId?: number;
      afterTaskId?: number;
    }) => tasks.move(taskId, { targetColumnId, beforeTaskId, afterTaskId }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["board", boardId] }),
    onError: () => {
      qc.invalidateQueries({ queryKey: ["board", boardId] });
      toast.error("Failed to move task");
    },
  });

  function onDragEnd(result: DropResult) {
    if (!result.destination || !board) return;

    const srcColId = Number(result.source.droppableId);
    const dstColId = Number(result.destination.droppableId);
    const taskId = Number(result.draggableId);

    const srcIdx = result.source.index;
    const dstIdx = result.destination.index;

    if (srcColId === dstColId && srcIdx === dstIdx) return;

    const dstCol = board.columns.find((c) => c.id === dstColId);
    if (!dstCol) return;

    // Optimistic update
    qc.setQueryData<BoardDetail>(["board", boardId], (old) => {
      if (!old) return old;
      const cols = old.columns.map((col) => ({ ...col, tasks: [...col.tasks] }));
      const src = cols.find((c) => c.id === srcColId)!;
      const dst = cols.find((c) => c.id === dstColId)!;
      const [moved] = src.tasks.splice(srcIdx, 1);
      dst.tasks.splice(dstIdx, 0, { ...moved, columnId: dstColId });
      return { ...old, columns: cols };
    });

    const dstTasks = dstCol.tasks.filter((t) => t.id !== taskId);
    const beforeTaskId = dstTasks[dstIdx]?.id;
    const afterTaskId = dstIdx > 0 ? dstTasks[dstIdx - 1]?.id : undefined;

    moveTask.mutate({ taskId, targetColumnId: dstColId, beforeTaskId, afterTaskId });
  }

  if (isLoading || !board) {
    return (
      <div className="flex items-center justify-center h-full">
        <Loader2 className="w-6 h-6 animate-spin text-violet-600" />
      </div>
    );
  }

  return (
    <div className="flex flex-col h-full">
      {/* Board header */}
      <div className="px-6 py-4 border-b border-slate-200 bg-white flex items-center justify-between flex-shrink-0">
        <div className="flex items-center gap-3">
          <Link
            href={`/workspaces/${board.workspaceId}`}
            className="text-slate-400 hover:text-slate-600 transition-colors"
          >
            <ArrowLeft className="w-4 h-4" />
          </Link>
          <div>
            <h1 className="text-lg font-bold text-slate-900">{board.name}</h1>
            {board.description && (
              <p className="text-xs text-slate-500">{board.description}</p>
            )}
          </div>
        </div>
        <button className="p-2 text-slate-400 hover:text-slate-600 hover:bg-slate-100 rounded-lg transition-colors">
          <Settings className="w-4 h-4" />
        </button>
      </div>

      {/* Kanban */}
      <div className="flex-1 overflow-x-auto overflow-y-hidden">
        <DragDropContext onDragEnd={onDragEnd}>
          <div className="flex gap-4 p-6 h-full items-start">
            {board.columns
              .sort((a, b) => a.position - b.position)
              .map((col) => (
                <div key={col.id}>
                  <BoardColumn
                    column={col}
                    onAddTask={(colId) => { setAddTaskColId(colId); setNewTaskTitle(""); }}
                    onTaskClick={(id) => setSelectedTaskId(id)}
                    onRename={async (colId, name) => {
                      await renameColumn.mutateAsync({ id: colId, name });
                    }}
                    onDelete={(colId) => deleteColumn.mutate(colId)}
                  />
                  {/* Inline add task form */}
                  {addTaskColId === col.id && (
                    <form
                      onSubmit={(e) => {
                        e.preventDefault();
                        if (newTaskTitle.trim())
                          addTask.mutate({ title: newTaskTitle.trim(), columnId: col.id });
                      }}
                      className="mt-2 bg-white border border-slate-200 rounded-xl p-2 shadow-sm w-64"
                    >
                      <textarea
                        autoFocus
                        value={newTaskTitle}
                        onChange={(e) => setNewTaskTitle(e.target.value)}
                        placeholder="Task title…"
                        rows={2}
                        className="w-full text-sm border-0 resize-none focus:outline-none p-1 text-slate-800"
                      />
                      <div className="flex gap-2 mt-1">
                        <button
                          type="submit"
                          disabled={!newTaskTitle.trim() || addTask.isPending}
                          className="px-3 py-1 bg-violet-600 hover:bg-violet-500 disabled:opacity-40 text-white text-xs font-medium rounded-lg flex items-center gap-1"
                        >
                          {addTask.isPending && <Loader2 className="w-3 h-3 animate-spin" />}
                          Add task
                        </button>
                        <button
                          type="button"
                          onClick={() => setAddTaskColId(null)}
                          className="px-3 py-1 text-slate-500 hover:text-slate-700 text-xs"
                        >
                          Cancel
                        </button>
                      </div>
                    </form>
                  )}
                </div>
              ))}

            {/* Add column */}
            <div className="flex-shrink-0 w-64">
              {addingColumn ? (
                <form
                  onSubmit={(e) => { e.preventDefault(); if (newColName.trim()) addColumn.mutate(newColName.trim()); }}
                  className="bg-white border border-slate-200 rounded-xl p-3 shadow-sm"
                >
                  <input
                    autoFocus
                    value={newColName}
                    onChange={(e) => setNewColName(e.target.value)}
                    placeholder="Column name"
                    className="w-full text-sm font-semibold text-slate-800 border-b border-slate-200 pb-1 focus:outline-none focus:border-violet-500 bg-transparent mb-2"
                  />
                  <div className="flex gap-2">
                    <button
                      type="submit"
                      disabled={!newColName.trim() || addColumn.isPending}
                      className="px-3 py-1 bg-violet-600 hover:bg-violet-500 disabled:opacity-40 text-white text-xs font-medium rounded-lg flex items-center gap-1"
                    >
                      {addColumn.isPending && <Loader2 className="w-3 h-3 animate-spin" />}
                      Add column
                    </button>
                    <button
                      type="button"
                      onClick={() => { setAddingColumn(false); setNewColName(""); }}
                      className="px-3 py-1 text-slate-500 hover:text-slate-700 text-xs"
                    >
                      Cancel
                    </button>
                  </div>
                </form>
              ) : (
                <button
                  onClick={() => setAddingColumn(true)}
                  className="flex items-center gap-2 w-full px-3 py-2.5 bg-white/60 hover:bg-white border border-dashed border-slate-300 hover:border-violet-300 text-slate-400 hover:text-violet-600 rounded-xl transition-all text-sm font-medium"
                >
                  <Plus className="w-4 h-4" />
                  Add column
                </button>
              )}
            </div>
          </div>
        </DragDropContext>
      </div>

      {/* Task modal */}
      {selectedTaskId && (
        <TaskModal
          taskId={selectedTaskId}
          onClose={() => setSelectedTaskId(null)}
          onDelete={() => qc.invalidateQueries({ queryKey: ["board", boardId] })}
        />
      )}
    </div>
  );
}

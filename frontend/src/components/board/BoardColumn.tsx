"use client";

import { useState } from "react";
import { Droppable } from "@hello-pangea/dnd";
import { Plus, MoreHorizontal, Pencil, Trash2, Loader2 } from "lucide-react";
import { cn } from "@/lib/utils";
import { TaskCard } from "./TaskCard";
import type { ColumnWithTasks } from "@/lib/types";

interface BoardColumnProps {
  column: ColumnWithTasks;
  onAddTask: (columnId: number) => void;
  onTaskClick: (taskId: number) => void;
  onRename: (columnId: number, name: string) => Promise<void>;
  onDelete: (columnId: number) => void;
}

export function BoardColumn({
  column,
  onAddTask,
  onTaskClick,
  onRename,
  onDelete,
}: BoardColumnProps) {
  const [menuOpen, setMenuOpen] = useState(false);
  const [renaming, setRenaming] = useState(false);
  const [nameValue, setNameValue] = useState(column.name);
  const [saving, setSaving] = useState(false);

  async function handleRename(e: React.FormEvent) {
    e.preventDefault();
    if (!nameValue.trim() || nameValue === column.name) {
      setRenaming(false);
      return;
    }
    setSaving(true);
    await onRename(column.id, nameValue.trim());
    setSaving(false);
    setRenaming(false);
  }

  return (
    <div className="flex flex-col w-64 flex-shrink-0">
      {/* Column header */}
      <div className="flex items-center justify-between px-1 mb-2">
        {renaming ? (
          <form onSubmit={handleRename} className="flex-1 flex items-center gap-1">
            <input
              autoFocus
              value={nameValue}
              onChange={(e) => setNameValue(e.target.value)}
              onBlur={handleRename}
              className="flex-1 px-2 py-1 text-sm font-semibold bg-white border border-violet-400 rounded-md focus:outline-none text-slate-800"
            />
            {saving && <Loader2 className="w-3.5 h-3.5 animate-spin text-slate-400" />}
          </form>
        ) : (
          <div className="flex items-center gap-2 min-w-0">
            <span className="text-sm font-semibold text-slate-700 truncate">
              {column.name}
            </span>
            <span className="text-xs bg-slate-200 text-slate-500 rounded-full px-1.5 py-0.5 font-medium tabular-nums">
              {column.tasks.length}
            </span>
          </div>
        )}

        <div className="relative flex-shrink-0 ml-1">
          <button
            onClick={() => setMenuOpen(!menuOpen)}
            className="p-1 rounded-md text-slate-400 hover:text-slate-600 hover:bg-slate-200 transition-colors"
          >
            <MoreHorizontal className="w-4 h-4" />
          </button>
          {menuOpen && (
            <>
              <div
                className="fixed inset-0 z-10"
                onClick={() => setMenuOpen(false)}
              />
              <div className="absolute right-0 top-8 z-20 w-40 bg-white border border-slate-200 rounded-lg shadow-lg py-1 text-sm">
                <button
                  onClick={() => { setMenuOpen(false); setRenaming(true); setNameValue(column.name); }}
                  className="flex items-center gap-2 w-full px-3 py-1.5 text-slate-700 hover:bg-slate-50"
                >
                  <Pencil className="w-3.5 h-3.5" />
                  Rename
                </button>
                <button
                  onClick={() => { setMenuOpen(false); onDelete(column.id); }}
                  className="flex items-center gap-2 w-full px-3 py-1.5 text-red-600 hover:bg-red-50"
                >
                  <Trash2 className="w-3.5 h-3.5" />
                  Delete
                </button>
              </div>
            </>
          )}
        </div>
      </div>

      {/* Task list */}
      <Droppable droppableId={String(column.id)}>
        {(provided, snapshot) => (
          <div
            ref={provided.innerRef}
            {...provided.droppableProps}
            className={cn(
              "flex-1 rounded-xl p-2 space-y-2 min-h-[80px] transition-colors",
              snapshot.isDraggingOver
                ? "bg-violet-50 border-2 border-dashed border-violet-300"
                : "bg-slate-100/60"
            )}
          >
            {column.tasks.map((task, index) => (
              <TaskCard
                key={task.id}
                task={task}
                index={index}
                onClick={() => onTaskClick(task.id)}
              />
            ))}
            {provided.placeholder}
          </div>
        )}
      </Droppable>

      {/* Add task */}
      <button
        onClick={() => onAddTask(column.id)}
        className="flex items-center gap-1.5 mt-2 px-2 py-1.5 text-slate-400 hover:text-slate-600 hover:bg-slate-200 rounded-lg transition-colors text-sm"
      >
        <Plus className="w-3.5 h-3.5" />
        Add task
      </button>
    </div>
  );
}

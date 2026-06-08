"use client";

import { Draggable } from "@hello-pangea/dnd";
import { Calendar, AlertCircle, ArrowUp, Minus, ArrowDown } from "lucide-react";
import { cn, priorityConfig, formatDate, getInitials } from "@/lib/utils";
import type { TaskSummary } from "@/lib/types";

const priorityIcons = {
  LOW: <ArrowDown className="w-3 h-3" />,
  MEDIUM: <Minus className="w-3 h-3" />,
  HIGH: <ArrowUp className="w-3 h-3" />,
  URGENT: <AlertCircle className="w-3 h-3" />,
};

export function TaskCard({
  task,
  index,
  onClick,
}: {
  task: TaskSummary;
  index: number;
  onClick: () => void;
}) {
  const pc = priorityConfig[task.priority];
  const isOverdue = task.dueDate && new Date(task.dueDate) < new Date();

  return (
    <Draggable draggableId={String(task.id)} index={index}>
      {(provided, snapshot) => (
        <div
          ref={provided.innerRef}
          {...provided.draggableProps}
          {...provided.dragHandleProps}
          onClick={onClick}
          className={cn(
            "bg-white border border-slate-200 rounded-lg p-3 cursor-pointer select-none",
            "hover:shadow-md hover:border-violet-200 transition-all",
            snapshot.isDragging && "shadow-lg rotate-1 border-violet-300"
          )}
        >
          {/* Priority badge */}
          <div className="flex items-center justify-between mb-2">
            <span
              className={cn(
                "inline-flex items-center gap-1 text-[11px] font-medium px-1.5 py-0.5 rounded",
                pc.bg
              )}
            >
              {priorityIcons[task.priority]}
              {pc.label}
            </span>
          </div>

          {/* Title */}
          <p className="text-sm font-medium text-slate-800 leading-snug mb-2.5 line-clamp-2">
            {task.title}
          </p>

          {/* Footer */}
          <div className="flex items-center justify-between">
            {task.dueDate ? (
              <span
                className={cn(
                  "flex items-center gap-1 text-[11px] font-medium",
                  isOverdue ? "text-red-500" : "text-slate-400"
                )}
              >
                <Calendar className="w-3 h-3" />
                {formatDate(task.dueDate)}
              </span>
            ) : (
              <span />
            )}

            {/* Assignees */}
            {task.assignees.length > 0 && (
              <div className="flex -space-x-1.5">
                {task.assignees.slice(0, 3).map((a) => (
                  <div
                    key={a.id}
                    title={a.fullName}
                    className="w-5 h-5 rounded-full bg-violet-600 border border-white flex items-center justify-center text-[9px] font-bold text-white"
                  >
                    {a.avatarUrl ? (
                      // eslint-disable-next-line @next/next/no-img-element
                      <img src={a.avatarUrl} alt={a.fullName} className="w-full h-full rounded-full object-cover" />
                    ) : (
                      getInitials(a.fullName)
                    )}
                  </div>
                ))}
                {task.assignees.length > 3 && (
                  <div className="w-5 h-5 rounded-full bg-slate-200 border border-white flex items-center justify-center text-[9px] font-semibold text-slate-600">
                    +{task.assignees.length - 3}
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      )}
    </Draggable>
  );
}

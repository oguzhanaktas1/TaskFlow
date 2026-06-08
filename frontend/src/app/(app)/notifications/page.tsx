"use client";

import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { Bell, CheckCheck, Loader2 } from "lucide-react";
import { notifications } from "@/lib/api";
import { formatRelative, cn } from "@/lib/utils";

export default function NotificationsPage() {
  const qc = useQueryClient();

  const { data, isLoading } = useQuery({
    queryKey: ["notifications"],
    queryFn: () => notifications.list(0, 50),
  });

  const markAll = useMutation({
    mutationFn: notifications.markAllRead,
    onSuccess: () => qc.invalidateQueries({ queryKey: ["notifications"] }),
  });

  const markOne = useMutation({
    mutationFn: (id: number) => notifications.markRead(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["notifications"] }),
  });

  const unread = data?.content.filter((n) => !n.read).length ?? 0;

  return (
    <div className="p-8 max-w-2xl">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Notifications</h1>
          <p className="text-sm text-slate-500 mt-0.5">
            {unread > 0 ? `${unread} unread` : "All caught up"}
          </p>
        </div>
        {unread > 0 && (
          <button
            onClick={() => markAll.mutate()}
            disabled={markAll.isPending}
            className="flex items-center gap-1.5 px-3 py-1.5 text-sm text-violet-600 hover:text-violet-700 font-medium"
          >
            <CheckCheck className="w-4 h-4" />
            Mark all read
          </button>
        )}
      </div>

      {isLoading ? (
        <div className="flex justify-center py-20">
          <Loader2 className="w-6 h-6 animate-spin text-violet-600" />
        </div>
      ) : data?.content.length === 0 ? (
        <div className="text-center py-20">
          <Bell className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <p className="text-slate-500 font-medium">No notifications</p>
        </div>
      ) : (
        <div className="space-y-1">
          {data?.content.map((n) => (
            <div
              key={n.id}
              onClick={() => !n.read && markOne.mutate(n.id)}
              className={cn(
                "flex items-start gap-3 p-4 rounded-xl transition-colors cursor-pointer",
                n.read
                  ? "bg-white border border-slate-200 hover:border-slate-300"
                  : "bg-violet-50 border border-violet-200 hover:border-violet-300"
              )}
            >
              <div
                className={cn(
                  "w-2 h-2 rounded-full mt-1.5 flex-shrink-0",
                  n.read ? "bg-slate-300" : "bg-violet-600"
                )}
              />
              <div className="flex-1 min-w-0">
                <p
                  className={cn(
                    "text-sm",
                    n.read ? "text-slate-600" : "text-slate-900 font-medium"
                  )}
                >
                  {n.message}
                </p>
                <p className="text-xs text-slate-400 mt-0.5">
                  {formatRelative(n.createdAt)}
                </p>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

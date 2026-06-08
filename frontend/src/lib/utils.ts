import { type ClassValue, clsx } from "clsx";
import { twMerge } from "tailwind-merge";
import { format, formatDistanceToNow } from "date-fns";
import type { Priority } from "./types";

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs));
}

export function formatDate(date: string) {
  return format(new Date(date), "MMM d, yyyy");
}

export function formatRelative(date: string) {
  return formatDistanceToNow(new Date(date), { addSuffix: true });
}

export function formatFileSize(bytes: number) {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

export const priorityConfig: Record<
  Priority,
  { label: string; color: string; bg: string }
> = {
  LOW: {
    label: "Low",
    color: "text-slate-500",
    bg: "bg-slate-100 text-slate-600",
  },
  MEDIUM: {
    label: "Medium",
    color: "text-blue-500",
    bg: "bg-blue-50 text-blue-700",
  },
  HIGH: {
    label: "High",
    color: "text-orange-500",
    bg: "bg-orange-50 text-orange-700",
  },
  URGENT: {
    label: "Urgent",
    color: "text-red-500",
    bg: "bg-red-50 text-red-700",
  },
};

export function getInitials(name: string) {
  return name
    .split(" ")
    .map((n) => n[0])
    .join("")
    .toUpperCase()
    .slice(0, 2);
}

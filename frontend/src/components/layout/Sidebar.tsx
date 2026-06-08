"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import {
  Zap,
  LayoutGrid,
  Bell,
  User,
  LogOut,
  ChevronRight,
  Plus,
} from "lucide-react";
import { cn, getInitials } from "@/lib/utils";
import { workspaces } from "@/lib/api";
import { useAuthStore } from "@/store/auth";
import { auth } from "@/lib/api";

export function Sidebar() {
  const pathname = usePathname();
  const router = useRouter();
  const { user, clear } = useAuthStore();

  const { data: wsList } = useQuery({
    queryKey: ["workspaces"],
    queryFn: workspaces.list,
    enabled: !!user,
  });

  async function handleLogout() {
    const { refreshToken } = useAuthStore.getState();
    if (refreshToken) await auth.logout(refreshToken);
    clear();
    router.replace("/login");
  }

  return (
    <aside className="w-56 flex-shrink-0 bg-[#0f0e17] flex flex-col h-screen overflow-hidden">
      {/* Logo */}
      <div className="px-4 py-5 flex items-center gap-2.5">
        <div className="w-8 h-8 bg-violet-600 rounded-lg flex items-center justify-center flex-shrink-0">
          <Zap className="w-4 h-4 text-white" />
        </div>
        <span className="text-white font-semibold text-sm">TaskFlow</span>
      </div>

      {/* Nav */}
      <nav className="px-3 space-y-0.5">
        <SidebarLink href="/workspaces" icon={<LayoutGrid className="w-4 h-4" />} active={pathname === "/workspaces"}>
          Workspaces
        </SidebarLink>
        <SidebarLink href="/notifications" icon={<Bell className="w-4 h-4" />} active={pathname === "/notifications"}>
          Notifications
        </SidebarLink>
        <SidebarLink href="/profile" icon={<User className="w-4 h-4" />} active={pathname === "/profile"}>
          Profile
        </SidebarLink>
      </nav>

      {/* Workspaces */}
      <div className="mt-6 px-3">
        <div className="flex items-center justify-between px-2 mb-1">
          <span className="text-xs font-semibold text-slate-500 uppercase tracking-wider">
            Workspaces
          </span>
          <Link href="/workspaces" className="text-slate-500 hover:text-slate-300 transition-colors">
            <Plus className="w-3.5 h-3.5" />
          </Link>
        </div>
        <div className="space-y-0.5">
          {wsList?.map((ws) => (
            <Link
              key={ws.id}
              href={`/workspaces/${ws.id}`}
              className={cn(
                "flex items-center justify-between px-2 py-1.5 rounded-md text-sm group transition-colors",
                pathname.startsWith(`/workspaces/${ws.id}`)
                  ? "bg-violet-600/20 text-violet-300"
                  : "text-slate-400 hover:text-slate-200 hover:bg-white/5"
              )}
            >
              <div className="flex items-center gap-2 min-w-0">
                <div className="w-5 h-5 rounded bg-violet-600/50 flex items-center justify-center text-[10px] font-bold text-violet-200 flex-shrink-0">
                  {ws.name[0].toUpperCase()}
                </div>
                <span className="truncate text-xs">{ws.name}</span>
              </div>
              <ChevronRight className="w-3 h-3 opacity-0 group-hover:opacity-100 flex-shrink-0" />
            </Link>
          ))}
        </div>
      </div>

      {/* User */}
      <div className="mt-auto p-3 border-t border-white/5">
        {user && (
          <div className="flex items-center gap-2.5 px-2 py-1.5 rounded-md group">
            <div className="w-7 h-7 rounded-full bg-violet-600 flex items-center justify-center text-xs font-semibold text-white flex-shrink-0">
              {getInitials(user.fullName)}
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-xs font-medium text-slate-300 truncate">{user.fullName}</p>
              <p className="text-[10px] text-slate-500 truncate">{user.email}</p>
            </div>
            <button
              onClick={handleLogout}
              className="text-slate-600 hover:text-slate-300 transition-colors p-1"
              title="Sign out"
            >
              <LogOut className="w-3.5 h-3.5" />
            </button>
          </div>
        )}
      </div>
    </aside>
  );
}

function SidebarLink({
  href,
  icon,
  active,
  children,
}: {
  href: string;
  icon: React.ReactNode;
  active: boolean;
  children: React.ReactNode;
}) {
  return (
    <Link
      href={href}
      className={cn(
        "flex items-center gap-2.5 px-2 py-1.5 rounded-md text-sm transition-colors",
        active
          ? "bg-violet-600/20 text-violet-300"
          : "text-slate-400 hover:text-slate-200 hover:bg-white/5"
      )}
    >
      {icon}
      <span className="text-xs font-medium">{children}</span>
    </Link>
  );
}

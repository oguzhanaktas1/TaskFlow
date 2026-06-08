"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { Loader2 } from "lucide-react";
import { useAuthStore } from "@/store/auth";
import { Sidebar } from "@/components/layout/Sidebar";

export default function AppLayout({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const { accessToken, _hydrated } = useAuthStore();

  useEffect(() => {
    if (_hydrated && !accessToken) {
      router.replace("/login");
    }
  }, [_hydrated, accessToken, router]);

  if (!_hydrated) {
    return (
      <div className="flex h-screen items-center justify-center bg-[#0f0e17]">
        <Loader2 className="w-6 h-6 animate-spin text-violet-500" />
      </div>
    );
  }

  if (!accessToken) return null;

  return (
    <div className="flex h-screen overflow-hidden bg-slate-50">
      <Sidebar />
      <main className="flex-1 overflow-y-auto">{children}</main>
    </div>
  );
}

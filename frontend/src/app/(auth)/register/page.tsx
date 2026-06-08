"use client";

import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useRouter } from "next/navigation";
import Link from "next/link";
import { toast } from "sonner";
import { Loader2, Zap } from "lucide-react";
import { auth } from "@/lib/api";
import { useAuthStore } from "@/store/auth";

const schema = z.object({
  fullName: z.string().min(2, "İsim en az 2 karakter olmalı"),
  email: z.string().email("Geçerli bir e-posta girin"),
  password: z.string().min(8, "Şifre en az 8 karakter olmalı"),
});

type FormData = z.infer<typeof schema>;

export default function RegisterPage() {
  const router = useRouter();
  const { setTokens, setUser } = useAuthStore();

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormData>({ resolver: zodResolver(schema) });

  async function onSubmit(data: FormData) {
    try {
      await auth.register(data.email, data.password, data.fullName);
      const tokens = await auth.login(data.email, data.password);
      setTokens(tokens.accessToken, tokens.refreshToken);
      const me = await auth.me();
      setUser(me);
      router.replace("/workspaces");
    } catch (err: unknown) {
      const status = (err as { response?: { status?: number } })?.response?.status;
      if (status === 429) {
        toast.error("Çok fazla istek. 1 dakika bekleyin.");
      } else if (status === 409) {
        toast.error("Bu e-posta zaten kayıtlı.");
      } else {
        toast.error("Kayıt başarısız. Lütfen tekrar deneyin.");
      }
    }
  }

  return (
    <div className="bg-white/10 backdrop-blur-xl border border-white/20 rounded-2xl p-8 shadow-2xl">
      <div className="flex items-center gap-2 mb-8">
        <div className="w-9 h-9 bg-violet-600 rounded-lg flex items-center justify-center">
          <Zap className="w-5 h-5 text-white" />
        </div>
        <span className="text-xl font-bold text-white">TaskFlow</span>
      </div>

      <h1 className="text-2xl font-bold text-white mb-1">Hesap oluştur</h1>
      <p className="text-slate-400 mb-8 text-sm">Projelerini yönetmeye başla</p>

      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <div>
          <label className="block text-sm font-medium text-slate-300 mb-1.5">
            Ad Soyad
          </label>
          <input
            {...register("fullName")}
            placeholder="Ahmet Yılmaz"
            autoComplete="name"
            className="w-full px-4 py-2.5 bg-white/10 border border-white/20 rounded-lg text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-violet-500 focus:border-transparent text-sm"
          />
          {errors.fullName && (
            <p className="text-red-400 text-xs mt-1">{errors.fullName.message}</p>
          )}
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-300 mb-1.5">
            E-posta
          </label>
          <input
            {...register("email")}
            type="email"
            placeholder="sen@ornek.com"
            autoComplete="email"
            className="w-full px-4 py-2.5 bg-white/10 border border-white/20 rounded-lg text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-violet-500 focus:border-transparent text-sm"
          />
          {errors.email && (
            <p className="text-red-400 text-xs mt-1">{errors.email.message}</p>
          )}
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-300 mb-1.5">
            Şifre
          </label>
          <input
            {...register("password")}
            type="password"
            placeholder="Min. 8 karakter"
            autoComplete="new-password"
            className="w-full px-4 py-2.5 bg-white/10 border border-white/20 rounded-lg text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-violet-500 focus:border-transparent text-sm"
          />
          {errors.password && (
            <p className="text-red-400 text-xs mt-1">{errors.password.message}</p>
          )}
        </div>

        <button
          type="submit"
          disabled={isSubmitting}
          className="w-full py-2.5 bg-violet-600 hover:bg-violet-500 disabled:opacity-50 text-white font-semibold rounded-lg transition-colors flex items-center justify-center gap-2 text-sm"
        >
          {isSubmitting ? (
            <>
              <Loader2 className="w-4 h-4 animate-spin" /> Hesap oluşturuluyor…
            </>
          ) : (
            "Hesap oluştur"
          )}
        </button>
      </form>

      <p className="text-center text-slate-400 text-sm mt-6">
        Zaten hesabın var mı?{" "}
        <Link
          href="/login"
          className="text-violet-400 hover:text-violet-300 font-medium"
        >
          Giriş yap
        </Link>
      </p>
    </div>
  );
}

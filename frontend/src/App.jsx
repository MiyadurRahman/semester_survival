import { useEffect, useState } from "react";
import { getHealth } from "./api/client.js";

export default function App() {
  const [status, setStatus] = useState("checking");

  useEffect(() => {
    getHealth()
      .then((data) => setStatus(data.status === "ok" ? "ok" : "error"))
      .catch(() => setStatus("error"));
  }, []);

  const badge = {
    checking: "bg-slate-600 text-slate-200",
    ok: "bg-emerald-500 text-emerald-950",
    error: "bg-red-500 text-red-950",
  }[status];

  const text = {
    checking: "Connecting to server...",
    ok: "Server: ok",
    error: "Server not reachable. Is Spring Boot running on port 8080?",
  }[status];

  return (
    <main className="min-h-screen grid place-items-center bg-slate-900 text-white p-6">
      <div className="text-center max-w-md">
        <p className="text-sm uppercase tracking-widest text-slate-400">Week 1 / Day 1</p>
        <h1 className="mt-2 text-5xl font-bold">Semester Survival</h1>
        <p className="mt-3 text-slate-300">
          Pass five courses, keep your tuition job, see your friends and still sleep.
        </p>
        <span className={`mt-8 inline-block rounded-full px-4 py-2 text-sm font-semibold ${badge}`}>
          {text}
        </span>
      </div>
    </main>
  );
}

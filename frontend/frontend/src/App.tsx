import { useState } from "react";
import AuthPage from "./auth/AuthPage.tsx";
import { clearUser, savedUser } from "./auth/auth.ts";
import Dashboard from "./transactions/Dashboard.tsx";
import { shiftMonth } from "./transactions/chartData.ts";

function App() {
    const [user, setUser] = useState(savedUser);
    const [month, setMonth] = useState(() => shiftMonth(new Date(), 0));
    const title = month.toLocaleDateString("en-US", { month: "long", year: "numeric" });

    const [year, setYear] = useState(month.getFullYear());

    function arrow(step: number, unit: "month" | "year") {
        return (
            <button
                type="button"
                aria-label={`${step < 0 ? "Previous" : "Next"} ${unit}`}
                onClick={() => {
                    if (unit === "year") setYear(current => current + step);
                    else setMonth(current => shiftMonth(current, step));
                }}
                className="relative grid size-8 after:absolute after:-inset-1.5 cursor-pointer place-items-center rounded-full border border-slate-200 bg-white text-slate-600 hover:bg-indigo-50 hover:text-indigo-700 focus-visible:outline-2 focus-visible:outline-indigo-600"
            >
                <svg aria-hidden="true" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                    <path d={step < 0 ? "M15 6l-6 6 6 6" : "M9 6l6 6-6 6"} />
                </svg>
            </button>
        );
    }

    if (!user) return <AuthPage onSignIn={setUser} />;

    return (
        <main className="min-h-screen bg-slate-50">
            <title>Finance Tracker</title>
            <header className="relative flex flex-wrap items-center justify-center gap-2 px-3 pt-5 pb-2">
                {arrow(-1, "month")}
                <h1 aria-live="polite">
                    <button
                        type="button"
                        popoverTarget="month-picker"
                        onClick={() => setYear(month.getFullYear())}
                        className="flex h-10 w-48 cursor-pointer items-center justify-center gap-1 rounded-lg text-xl font-bold text-slate-900 hover:bg-slate-100 focus-visible:outline-indigo-600"
                    >
                        {title}
                        <svg aria-hidden="true" width="16" height="16" viewBox="0 0 16 16" className="text-slate-500">
                            <path d="M4 6l4 4 4-4" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" />
                        </svg>
                    </button>
                </h1>
                {arrow(1, "month")}
                <div
                    id="month-picker"
                    popover="auto"
                    role="group"
                    aria-label="Choose a month"
                    className="fixed inset-x-0 top-16 bottom-auto mx-auto my-0 w-72 max-w-[95vw] rounded-2xl border border-slate-200 bg-white p-4 text-slate-900 shadow-lg"
                >
                    <div className="flex items-center justify-between">
                        {arrow(-1, "year")}
                        <span aria-live="polite" className="font-semibold">{year}</span>
                        {arrow(1, "year")}
                    </div>
                    <div className="mt-3 grid grid-cols-3 gap-1">
                        {Array.from({ length: 12 }, (_, index) => {
                            const date = new Date(year, index, 1);
                            return (
                                <button
                                    key={index}
                                    type="button"
                                    popoverTarget="month-picker"
                                    popoverTargetAction="hide"
                                    aria-pressed={date.getTime() === month.getTime()}
                                    onClick={() => setMonth(date)}
                                    className="h-10 cursor-pointer rounded-lg text-sm font-medium hover:bg-indigo-50 focus-visible:outline-indigo-600 aria-pressed:bg-indigo-600 aria-pressed:text-white"
                                >
                                    {date.toLocaleDateString("en-US", { month: "short" })}
                                </button>
                            );
                        })}
                    </div>
                </div>
                <div className="flex items-center justify-center gap-3 text-sm text-slate-600 max-md:basis-full md:absolute md:right-4">
                    <span className="max-w-40 truncate">{user}</span>
                    <button
                        type="button"
                        onClick={() => {
                            clearUser();
                            setUser(null);
                        }}
                        className="h-8 cursor-pointer rounded-lg border border-slate-200 bg-white px-3 font-medium hover:bg-indigo-50 hover:text-indigo-700 focus-visible:outline-2 focus-visible:outline-indigo-600"
                    >
                        Sign out
                    </button>
                </div>
            </header>
            <Dashboard month={month} />
        </main>
    );
}

export default App;

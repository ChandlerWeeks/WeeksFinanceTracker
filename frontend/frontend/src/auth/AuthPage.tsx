import { useState, type ComponentProps } from "react";
import { login, register, saveUser } from "./auth.ts";

function Field({ label, type, ...props }: ComponentProps<"input"> & { label: string }) {
    const [visible, setVisible] = useState(false);
    const password = type === "password";
    return (
        <div>
            <label htmlFor={props.name} className="mb-2 block text-sm font-medium">{label}</label>
            <div className="relative">
                <input
                    {...props}
                    id={props.name}
                    type={visible ? "text" : type}
                    required
                    autoCapitalize="none"
                    spellCheck={false}
                    className={`h-10 w-full rounded-lg border border-[#d3e0f2] bg-white pl-3 shadow-xs placeholder:text-slate-500 focus-visible:border-[#1a73e8] focus-visible:outline-2 focus-visible:outline-[#1a73e8]/30 ${password ? "pr-11" : "pr-3"}`}
                />
                {password && (
                    <button
                        type="button"
                        aria-label={`Show ${label.toLowerCase()}`}
                        aria-pressed={visible}
                        onClick={() => setVisible(!visible)}
                        className="absolute inset-y-0 right-0 grid w-10 cursor-pointer place-items-center rounded-lg text-slate-500 hover:text-slate-800 focus-visible:outline-2 focus-visible:outline-[#1a73e8]"
                    >
                        <svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                            <path d="M2 12s3.5-6.5 10-6.5S22 12 22 12s-3.5 6.5-10 6.5S2 12 2 12z" />
                            <circle cx="12" cy="12" r="3" />
                            {visible && <path d="M4 4l16 16" />}
                        </svg>
                    </button>
                )}
            </div>
        </div>
    );
}

export default function AuthPage({ onSignIn }: { onSignIn: (username: string) => void }) {
    const [registering, setRegistering] = useState(false);
    const [created, setCreated] = useState("");
    const [error, setError] = useState("");
    const [pending, setPending] = useState(false);
    const title = registering ? "Create Account" : "Sign In";

    async function submit(form: FormData) {
        const value = (name: string) => String(form.get(name) ?? "");
        const username = value("username").trim();
        setError("");
        setPending(true);
        try {
            if (registering) {
                await register(username, value("email").trim(), value("password"), value("verify"));
                setCreated(username);
                setRegistering(false);
            } else {
                await login(username, value("password"));
                saveUser(username, form.has("remember"));
                onSignIn(username);
            }
        } catch (reason) {
            setError((reason as Error).message);
        } finally {
            setPending(false);
        }
    }

    return (
        <main className="grid min-h-screen place-items-center bg-linear-to-br from-[#fbfcff] to-[#e6f1fe] p-4 text-[#0f2747]">
            <title>{title}</title>
            <section className="w-full max-w-[424px] rounded-2xl border border-[#d3e0f2] bg-white px-7 py-8 shadow-lg shadow-slate-300/50">
                <h1 className="mb-10 text-center text-2xl font-semibold text-[#12305c]">{title}</h1>
                {/* The key gives each form fresh fields when switching. */}
                <form
                    key={title}
                    onSubmit={event => {
                        event.preventDefault();
                        void submit(new FormData(event.currentTarget));
                    }}
                    className="space-y-6"
                >
                    {created && !registering && <p role="status" className="text-sm text-emerald-700">Account created. You can sign in now.</p>}
                    {registering && <Field label="Email Address" name="email" type="email" placeholder="name@example.com" autoComplete="email" />}
                    <Field
                        label="Username"
                        name="username"
                        type="text"
                        placeholder={registering ? "Choose a username" : "Enter your username"}
                        pattern=".*\S.*"
                        title="Enter a username"
                        defaultValue={registering ? "" : created}
                        autoComplete="username"
                    />
                    <Field label="Password" name="password" type="password" placeholder="••••••••" autoComplete={registering ? "new-password" : "current-password"} />
                    {registering
                        ? <Field label="Verify Password" name="verify" type="password" placeholder="••••••••" autoComplete="new-password" />
                        : <label className="flex w-fit items-center gap-2 text-sm">
                            <input type="checkbox" name="remember" className="size-4 accent-[#1a73e8]" />
                            Remember me
                        </label>}
                    {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
                    <button
                        disabled={pending}
                        className="h-10 w-full cursor-pointer rounded-lg bg-[#1a73e8] font-medium text-white shadow-sm hover:bg-[#1765cc] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#1a73e8] disabled:cursor-wait disabled:opacity-60"
                    >
                        {registering ? "Register" : "Sign In"}
                    </button>
                </form>
                <p className="mt-4 text-center text-sm text-slate-600">
                    {registering ? "Already have an account? " : "Don’t have an account? "}
                    <button
                        type="button"
                        disabled={pending}
                        onClick={() => {
                            setRegistering(!registering);
                            setCreated("");
                            setError("");
                        }}
                        className="cursor-pointer rounded text-[#1a6fd6] hover:underline focus-visible:outline-2 focus-visible:outline-[#1a73e8]"
                    >
                        {registering ? "Sign in" : "Sign up"}
                    </button>
                </p>
            </section>
        </main>
    );
}

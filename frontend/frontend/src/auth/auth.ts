async function post(path: string, body: object, rejected: string) {
    const response = await fetch(path, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
    }).catch(() => null);
    if (response?.ok) return response;
    // Spring Security answers 403 with no body for bad credentials and for duplicate registrations.
    const refused = response && [400, 401, 403, 409].includes(response.status);
    throw new Error(refused ? rejected : "The sign-in service is unavailable. Please try again later.");
}

export async function login(username: string, password: string): Promise<string> {
    const response = await post("/auth/login", { username, password }, "Incorrect username or password.");
    return readUsername(response);
}

export async function currentUser(signal?: AbortSignal): Promise<string | null> {
    const response = await fetch("/auth/me", { signal, cache: "no-store" });
    if (response.status === 401 || response.status === 403) return null;
    if (!response.ok) throw new Error("Could not check your session.");
    return readUsername(response);
}

async function readUsername(response: Response): Promise<string> {
    const user = await response.json().catch(() => null);
    if (typeof user?.username !== "string" || !user.username.trim()) {
        throw new Error("The sign-in service returned an invalid response.");
    }
    return user.username;
}

export async function logout() {
    // Spring redirects to /login?logout after invalidating the session.
    const response = await fetch("/logout", { method: "POST", redirect: "manual" });
    if (!response.ok && response.type !== "opaqueredirect") throw new Error("Sign out failed.");
}

export async function register(username: string, email: string, password: string, verify: string) {
    if (password !== verify) throw new Error("Passwords do not match.");
    // BCrypt only accepts 72 bytes.
    if (new TextEncoder().encode(password).length > 72) throw new Error("Password is too long (72 bytes maximum).");
    await post("/auth/register", { username, email, password },
        "Could not create the account. That username or email may already be in use.");
}

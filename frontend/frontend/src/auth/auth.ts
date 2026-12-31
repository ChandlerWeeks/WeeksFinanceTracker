const KEY = "username";

// ponytail: display-only sign-in state. /auth/login issues no session or token, so this protects nothing;
// replace it with the server's session once the backend creates one.
export function savedUser() {
    return localStorage.getItem(KEY) ?? sessionStorage.getItem(KEY);
}

export function saveUser(username: string, remember: boolean) {
    (remember ? localStorage : sessionStorage).setItem(KEY, username);
}

export function clearUser() {
    localStorage.removeItem(KEY);
    sessionStorage.removeItem(KEY);
}

async function post(path: string, body: object, rejected: string) {
    const response = await fetch(path, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
    }).catch(() => null);
    if (response?.ok) return;
    // Spring Security answers 403 with no body for bad credentials and for duplicate registrations.
    const refused = response && [400, 401, 403, 409].includes(response.status);
    throw new Error(refused ? rejected : "The sign-in service is unavailable. Please try again later.");
}

export function login(username: string, password: string) {
    return post("/auth/login", { username, password }, "Incorrect username or password.");
}

export async function register(username: string, email: string, password: string, verify: string) {
    if (password !== verify) throw new Error("Passwords do not match.");
    // BCrypt only accepts 72 bytes.
    if (new TextEncoder().encode(password).length > 72) throw new Error("Password is too long (72 bytes maximum).");
    await post("/auth/register", { username, email, password },
        "Could not create the account. That username or email may already be in use.");
}

import assert from "node:assert/strict";
import test from "node:test";
import { currentUser, login, logout, register } from "../src/auth/auth.ts";

test("login posts credentials and distinguishes rejection from an outage", async t => {
    const fetch = t.mock.method(globalThis, "fetch", async () => Response.json({ id: "123", username: "Sam", email: "sam@example.com" }));
    assert.equal(await login("sam", "secret"), "Sam");
    const [path, request] = fetch.mock.calls[0].arguments;
    assert.equal(path, "/auth/login");
    assert.deepEqual(JSON.parse(request.body), { username: "sam", password: "secret" });

    fetch.mock.mockImplementation(async () => new Response(null));
    await assert.rejects(login("sam", "secret"), /invalid response/);
    fetch.mock.mockImplementation(async () => new Response(null, { status: 403 }));
    await assert.rejects(login("sam", "wrong"), /Incorrect username or password/);
    fetch.mock.mockImplementation(async () => new Response(null, { status: 500 }));
    await assert.rejects(login("sam", "secret"), /unavailable/);
    fetch.mock.mockImplementation(async () => { throw new TypeError("offline"); });
    await assert.rejects(login("sam", "secret"), /unavailable/);
});

test("register rejects bad passwords before sending and never sends the verify field", async t => {
    const fetch = t.mock.method(globalThis, "fetch", async () => new Response(null, { status: 200 }));
    await assert.rejects(register("sam", "s@example.com", "one", "two"), /do not match/);
    await assert.rejects(register("sam", "s@example.com", "é".repeat(37), "é".repeat(37)), /too long/);
    assert.equal(fetch.mock.callCount(), 0);
    await register("sam", "s@example.com", "secret", "secret");
    assert.deepEqual(JSON.parse(fetch.mock.calls[0].arguments[1].body), { username: "sam", email: "s@example.com", password: "secret" });
});

test("logout accepts Spring's redirect and reports failures", async t => {
    const fetch = t.mock.method(globalThis, "fetch", async () => ({ type: "opaqueredirect", ok: false }));
    await logout();
    assert.deepEqual(fetch.mock.calls[0].arguments, ["/logout", { method: "POST", redirect: "manual" }]);
    fetch.mock.mockImplementation(async () => new Response(null, { status: 500 }));
    await assert.rejects(logout(), /Sign out failed/);
});

test("session check restores a user and distinguishes expiration from an outage", async t => {
    const fetch = t.mock.method(globalThis, "fetch", async () => Response.json({ username: "Sam" }));
    assert.equal(await currentUser(), "Sam");
    assert.equal(fetch.mock.calls[0].arguments[0], "/auth/me");
    for (const status of [401, 403]) {
        fetch.mock.mockImplementation(async () => new Response(null, { status }));
        assert.equal(await currentUser(), null);
    }
    fetch.mock.mockImplementation(async () => new Response(null, { status: 500 }));
    await assert.rejects(currentUser(), /check your session/);
});

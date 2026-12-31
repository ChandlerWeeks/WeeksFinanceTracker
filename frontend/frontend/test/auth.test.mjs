import assert from "node:assert/strict";
import test from "node:test";
import { login, register } from "../src/auth/auth.ts";

test("login posts credentials and distinguishes rejection from an outage", async t => {
    const fetch = t.mock.method(globalThis, "fetch", async () => new Response(null, { status: 200 }));
    await login("sam", "secret");
    const [path, request] = fetch.mock.calls[0].arguments;
    assert.equal(path, "/auth/login");
    assert.deepEqual(JSON.parse(request.body), { username: "sam", password: "secret" });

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

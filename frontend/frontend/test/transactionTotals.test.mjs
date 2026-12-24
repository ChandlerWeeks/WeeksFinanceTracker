import assert from "node:assert/strict";
import test from "node:test";
import { transactionTotals } from "../src/transactions/transactionTotals.ts";

test("only deposits count as income and withdrawals reduce net cash flow", () => {
    const rows = [
        { type: "DEPOSIT", amount: 100, currency: "USD" },
        { type: "WITHDRAW", amount: 150, currency: "USD" },
    ];
    assert.deepEqual(transactionTotals(rows), {
        income: 100, spending: 150, cashFlow: -50,
    });
});

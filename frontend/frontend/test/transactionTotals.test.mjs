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

import { chartData, sampleTransactions, shiftMonth, formatCents } from "../src/transactions/chartData.ts";

test("December categories match the last expense bar and exclude deposits and prior months", () => {
    const row = { transactionDate: "2026-12-01", currency: "USD", type: "WITHDRAW", category: "HOUSING", amount: 150 };
    const result = chartData([row, row, { ...row, type: "DEPOSIT" }, { ...row, transactionDate: "2026-07-31" }], new Date(2026, 11, 1));
    assert.deepEqual(result.categories, [["Housing", 300]]);
    assert.deepEqual(result.expenses, [150, 0, 0, 0, 0, 300]);
    assert.equal(result.income[5], 150);
    const today = new Date(2026, 11, 1);
    const sample = chartData(sampleTransactions(today), today);
    assert.equal(sample.categories.reduce((sum, [, value]) => sum + value, 0), sample.expenses[5]);
    assert.equal(formatCents(150), "$1.50");
});

test("month navigation rolls across years and keeps the trend aligned on short months", () => {
    const december = new Date(2026, 11, 31);
    const january = shiftMonth(december, 1);
    assert.deepEqual(january, new Date(2027, 0, 1));
    assert.deepEqual(shiftMonth(january, -1), new Date(2026, 11, 1));
    assert.deepEqual(shiftMonth(new Date(2027, 0, 31), 1), new Date(2027, 1, 1));
    const next = chartData(sampleTransactions(december), january);
    assert.deepEqual(next.months, ["Aug", "Sep", "Oct", "Nov", "Dec", "Jan"]);
    assert.equal(next.expenses[4], 386831);
    assert.deepEqual(next.totals, { income: 0, spending: 0, cashFlow: 0 });
    assert.deepEqual(next.categories, []);
});

import MonthlyTransactionsComponent from "./MonthlyTransactionsComponent.tsx";
import { transactionTotals } from "./transactionTotals.ts";

import { useState, useEffect } from "react";

function Dashboard() {
    const [totals, setTotals] = useState<ReturnType<typeof transactionTotals> | null>(null);
    const [failed, setFailed] = useState(false);

    useEffect(() => {
        const controller = new AbortController();
        async function loadTransactions() {
            const response = await fetch("/transactions?month=2026-12", { signal: controller.signal });
            if (!response.ok) throw new Error("Transaction request failed");
            const transactions = await response.json();
            if (!Array.isArray(transactions)) throw new Error("Expected a transaction list");
            if (!controller.signal.aborted) setTotals(transactionTotals(transactions));
        }
        loadTransactions().catch(() => {
            if (!controller.signal.aborted) setFailed(true);
        });
        return () => controller.abort();
    }, []);

    return (
        <div className="flex space-between">
            {failed && <p role="alert">Could not calculate transaction totals.</p>}
            {totals && <>
                <MonthlyTransactionsComponent title="December Total Income" value={totals.income} />
                <MonthlyTransactionsComponent title="December Spending" value={totals.spending} />
                <MonthlyTransactionsComponent title="December Net Cash Flow" value={totals.cashFlow} />
            </>}
            <MonthlyTransactionsComponent title="Total Savings" value={0} />
        </div>
    )
}

export default Dashboard;

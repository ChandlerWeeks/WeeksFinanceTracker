import { useState, useEffect } from "react";
import ChartRow from "./ChartRow.tsx";
import MonthlyTransactionsComponent from "./MonthlyTransactionsComponent.tsx";
import { chartData, sampleTransactions, type ChartTransaction } from "./chartData.ts";
import { transactionTotals } from "./transactionTotals.ts";

export default function Dashboard({ month, onUnauthorized }: { month: Date; onUnauthorized: () => void }) {
    const [rows, setRows] = useState<ChartTransaction[] | null>(null);
    const [error, setError] = useState("");

    useEffect(() => {
        const controller = new AbortController();
        async function loadTransactions() {
            const response = await fetch("/transactions", { signal: controller.signal });
            if (controller.signal.aborted) return;
            if (response.status === 401) return onUnauthorized();
            if (response.status === 403) {
                setError("Access denied. Sign out and sign in again, or check your permissions.");
                return;
            }
            if (!response.ok) throw new Error("Transaction request failed");
            const transactions = await response.json();
            if (!Array.isArray(transactions) || transactions.some(row =>
                typeof row.transactionDate !== "string" || typeof row.category !== "string"
            )) throw new Error("Invalid transaction list");
            transactionTotals(transactions);
            if (!controller.signal.aborted) setRows(transactions);
        }
        loadTransactions().catch(() => {
            if (controller.signal.aborted) return;
            setError("Transactions unavailable. Showing sample data.");
            setRows(sampleTransactions(new Date()));
        });
        return () => controller.abort();
    }, [onUnauthorized]);

    if (!rows) return <p role="status" className="m-3">{error || "Loading transactions…"}</p>;

    const data = chartData(rows, month);
    const name = month.toLocaleDateString("en-US", { month: "long" });
    return (
        <>
            {error && <p role="status" className="m-3 text-sm text-slate-600">{error}</p>}
            <div className="grid sm:grid-cols-2 lg:grid-cols-4">
                <MonthlyTransactionsComponent title={`${name} Total Income`} value={data.totals.income} />
                <MonthlyTransactionsComponent title={`${name} Spending`} value={data.totals.spending} />
                <MonthlyTransactionsComponent title={`${name} Net Cash Flow`} value={data.totals.cashFlow} />
                <MonthlyTransactionsComponent title="Total Savings" value={0} />
            </div>
            <ChartRow data={data} />
        </>
    );
}

import { useState, useEffect } from "react";
import ChartRow from "./ChartRow.tsx";
import MonthlyTransactionsComponent from "./MonthlyTransactionsComponent.tsx";
import { chartData, sampleTransactions, type ChartTransaction } from "./chartData.ts";
import { transactionTotals } from "./transactionTotals.ts";

export default function Dashboard({ month }: { month: Date }) {
    const [rows, setRows] = useState<ChartTransaction[] | null>(null);
    const [failed, setFailed] = useState(false);

    useEffect(() => {
        const controller = new AbortController();
        async function loadTransactions() {
            const response = await fetch("/transactions", { signal: controller.signal });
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
            setFailed(true);
            setRows(sampleTransactions(new Date()));
        });
        return () => controller.abort();
    }, []);

    if (!rows) return <p role="status" className="m-3">Loading transactions…</p>;

    const data = chartData(rows, month);
    const name = month.toLocaleDateString("en-US", { month: "long" });
    return (
        <>
            {failed && <p role="status" className="m-3 text-sm text-slate-600">Transactions unavailable. Showing sample data.</p>}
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

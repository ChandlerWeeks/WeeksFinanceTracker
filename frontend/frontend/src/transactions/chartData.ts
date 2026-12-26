import { transactionTotals, type Transaction } from "./transactionTotals.ts";

export function shiftMonth(date: Date, offset: number) {
    return new Date(date.getFullYear(), date.getMonth() + offset, 1);
}

function monthKey(date: Date) {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}`;
}

export type ChartTransaction = Transaction & { transactionDate: string; category: string };

export function chartData(rows: ChartTransaction[], selected: Date) {
    const dates = Array.from({ length: 6 }, (_, i) => shiftMonth(selected, i - 5));
    const months = dates.map(date => date.toLocaleDateString("en-US", { month: "short" }));
    const categories = new Map<string, number>();
    const monthly = dates.map((date, index) => {
        const month = monthKey(date);
        const transactions = rows.filter(row => row.transactionDate.startsWith(month));
        const totals = transactionTotals(transactions);
        if (index === months.length - 1) {
            for (const { type, category, amount } of transactions) {
                if (type !== "WITHDRAW") continue;
                const name = category === category.toUpperCase() ? category[0] + category.slice(1).toLowerCase() : category;
                categories.set(name, (categories.get(name) ?? 0) + amount);
            }
        }
        return totals;
    });
    return {
        months,
        range: new Intl.DateTimeFormat("en-US", { month: "short", year: "numeric" }).formatRange(dates[0], selected),
        totals: monthly[5],
        categories: [...categories].sort((a, b) => b[1] - a[1]),
        income: monthly.map(m => m.income),
        expenses: monthly.map(m => m.spending),
    };
}

export function sampleTransactions(today: Date): ChartTransaction[] {
    const rows: ChartTransaction[] = [];
    const expenses = [495000, 520000, 480000, 510000, 550000];
    const categories: [string, number][] = [
        ["Housing", 220000], ["Groceries", 57350], ["Shopping", 40980],
        ["Utilities", 26449], ["Dining & Date Nights", 25525],
        ["Transportation", 11630], ["Subscriptions", 4897],
    ];
    [1240000, 1260000, 1280000, 1310000, 1310000, 1310000].forEach((amount, i) => {
        const base = { transactionDate: monthKey(shiftMonth(today, i - 5)) + "-01", currency: "USD" };
        rows.push({ ...base, type: "DEPOSIT", category: "Income", amount });
        if (i < expenses.length) {
            rows.push({ ...base, type: "WITHDRAW", category: "Other", amount: expenses[i] });
        } else {
            for (const [category, value] of categories) {
                rows.push({ ...base, type: "WITHDRAW", category, amount: value });
            }
        }
    });
    return rows;
}

export const colors = ["#4f46e5", "#10b981", "#f43f5e", "#0ea5e9", "#f59e0b", "#8b5cf6", "#64748b"];

const dollars = new Intl.NumberFormat("en-US", {
    style: "currency", currency: "USD", trailingZeroDisplay: "stripIfInteger",
});

export function formatCents(cents: number) {
    return dollars.format(cents / 100);
}

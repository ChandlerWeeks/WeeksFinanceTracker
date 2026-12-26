import { BarElement, CategoryScale, Chart, LinearScale, Tooltip } from "chart.js";
import { Bar } from "react-chartjs-2";
import SpendingByCategory from "./SpendingByCategory.tsx";
import { formatCents, type chartData } from "./chartData.ts";

Chart.register(BarElement, CategoryScale, LinearScale, Tooltip);

export default function ChartRow({ data }: { data: ReturnType<typeof chartData> }) {
    const { months } = data;
    const datasets = [
        { label: "Income", data: data.income, backgroundColor: "#10b981" },
        { label: "Expenses", data: data.expenses, backgroundColor: "#6366f1" },
    ];

    return (
        <div className="p-3">
            <div className="grid gap-6 lg:grid-cols-[minmax(475px,7fr)_10fr]">
                <SpendingByCategory categories={data.categories} />
                <section className="dashboard-card">
                    <div className="flex flex-wrap items-center justify-between gap-3">
                        <div>
                            <h2>6-Month Cash Flow Trend</h2>
                            <p className="text-xs text-slate-500">Income vs. Expenses ({data.range})</p>
                        </div>
                        <div className="flex gap-3 text-xs text-slate-600">
                            {datasets.map(({ label, backgroundColor }) => (
                                <span key={label} className="flex items-center gap-1.5">
                                    <span className="size-2.5 rounded-full" style={{ backgroundColor }} />{label}
                                </span>
                            ))}
                        </div>
                    </div>
                    <div className="relative mt-5 h-56">
                        <Bar
                            role="img"
                            aria-label={months.map((month, i) => `${month} income ${formatCents(data.income[i])}, expenses ${formatCents(data.expenses[i])}`).join(". ")}
                            data={{ labels: months, datasets }}
                            options={{
                                maintainAspectRatio: false,
                                datasets: { bar: { borderRadius: 6, barPercentage: 0.72, maxBarThickness: 32 } },
                                scales: {
                                    x: { grid: { display: false }, ticks: { color: "#64748b" } },
                                    y: {
                                        beginAtZero: true,
                                        border: { display: false },
                                        grid: { color: "#f1f5f9" },
                                        ticks: {
                                            maxTicksLimit: 8,
                                            color: "#64748b",
                                            callback: value => Number(value) >= 100000 ? `$${Number(value) / 100000}k` : formatCents(Number(value)),
                                        },
                                    },
                                },
                                plugins: {
                                    legend: { display: false },
                                    tooltip: { callbacks: { label: item => `${item.dataset.label}: ${formatCents(Number(item.raw))}` } },
                                },
                            }}
                        />
                    </div>
                </section>
            </div>
        </div>
    );
}

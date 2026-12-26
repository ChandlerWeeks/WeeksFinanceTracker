import PieChart from "./PieChart.tsx";
import { colors, formatCents } from "./chartData.ts";

export default function SpendingByCategory({ categories }: { categories: [string, number][] }) {
    const total = categories.reduce((sum, [, amount]) => sum + amount, 0);
    return (
        <section className="dashboard-card @container flex flex-col">
            <h2>Spending by Category</h2>
            <p className="text-xs text-slate-500">Monthly spending breakdown</p>
            {total === 0 ? <p className="m-auto py-8">No spending this month.</p> :
                <div className="flex grow flex-col items-center justify-center gap-5 pt-5 @min-[430px]:flex-row">
                    <PieChart categories={categories} />
                    <dl className="w-full min-w-0 space-y-2 text-xs">
                        {categories.map(([name, amount], index) => (
                            <div key={name} className="flex items-center gap-2">
                                <dt className="flex min-w-0 grow items-center gap-2 wrap-anywhere text-slate-700">
                                    <span className="size-2.5 shrink-0 rounded-full" style={{ backgroundColor: colors[index % colors.length] }} />
                                    {name}
                                </dt>
                                <dd className="font-semibold">{formatCents(amount)}</dd>
                                <dd className="w-9 shrink-0 text-right text-slate-500">{Math.round(amount / total * 100)}%</dd>
                            </div>
                        ))}
                    </dl>
                </div>
            }
        </section>
    );
}

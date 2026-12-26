import { ArcElement, Chart, Tooltip } from "chart.js";
import { Doughnut } from "react-chartjs-2";

import { colors, formatCents } from "./chartData.ts";

Chart.register(ArcElement, Tooltip);

export default function PieChart({ categories }: { categories: [string, number][] }) {
    return (
        <div className="relative aspect-square w-44 max-w-full shrink-0" aria-hidden="true">
            <Doughnut
                data={{
                    labels: categories.map(([name]) => name),
                    datasets: [{ data: categories.map(([, value]) => value), backgroundColor: colors }],
                }}
                options={{
                    cutout: "69%",
                    plugins: {
                        legend: { display: false },
                        tooltip: { callbacks: { label: item => formatCents(item.parsed) } },
                    },
                }}
            />
        </div>
    );
}

interface TransactionComponentProps {
    title: string;
    value: number;
}

function formatCents(cents: number): string {
    return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD',
    }).format(cents / 100);
}

function MonthlyTransactionsComponent(props: TransactionComponentProps) {
    return (
        <div className="dashboard-card m-3 wrap-anywhere">
            <h2>{props.title}</h2>
            <p className="mt-2 text-3xl font-semibold tracking-tight">
                {formatCents(props.value)}
            </p>
        </div>
    )
}

export default MonthlyTransactionsComponent;

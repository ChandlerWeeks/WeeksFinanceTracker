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
        <div className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm w-full m-3">
            <h4 className="text-base font-medium text-gray-500">{props.title}</h4>
            <p className="mt-2 text-3xl font-semibold tracking-tight text-gray-900">
                {formatCents(props.value)}
            </p>
        </div>
    )
}

export default MonthlyTransactionsComponent;

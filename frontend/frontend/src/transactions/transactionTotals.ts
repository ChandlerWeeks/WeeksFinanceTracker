export interface Transaction {
    amount: number;
    currency: string;
    type: "DEPOSIT" | "WITHDRAW";
}

export function transactionTotals(transactions: Transaction[]) {
    let spending = 0;
    let income = 0;

    for (const { amount, currency, type } of transactions) {
        if (currency !== "USD" || !Number.isSafeInteger(amount)) {
            throw new Error("Expected an amount in USD cents");
        }
        if (type === "WITHDRAW") spending += amount;
        else if (type === "DEPOSIT") income += amount;
        else throw new Error("Unknown transaction type");
    }
    return { income, spending, cashFlow: income - spending };
}

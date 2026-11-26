import { euros } from "../format";
import type { Expense, Member } from "../types";

type Props = {
    members: Member[];
    expenses: Expense[];
};

const headCell = "debt-table__cell debt-table__cell--head";
const moneyCell = "debt-table__cell debt-table__cell--money";

const ExpenseList = ({ members, expenses }: Props) => {
    const nameOf = (id: number) =>
        members.find((member) => member.id === id)?.name ?? `#${id}`;

    const participants = (expense: Expense) =>
        Object.entries(expense.shares)
            .map(([id, share]) =>
                share === null
                    ? nameOf(Number(id))
                    : `${nameOf(Number(id))} ${euros(share)}`,
            )
            .join(", ");

    return (
        <section className="card">
            <h2 className="card__title">Išlaidos</h2>
            {expenses.length === 0 ? (
                <p className="transfer-list__empty">Išlaidų nėra.</p>
            ) : (
                <table className="debt-table">
                    <thead>
                        <tr>
                            <th className={headCell}>Aprašymas</th>
                            <th className={headCell}>Sumokėjo</th>
                            <th className={headCell}>Dalijama</th>
                            <th className={`${headCell} debt-table__cell--money`}>
                                Suma
                            </th>
                        </tr>
                    </thead>
                    <tbody>
                        {expenses.map((expense) => (
                            <tr key={expense.id}>
                                <td className="debt-table__cell">
                                    {expense.description || "–"}
                                </td>
                                <td className="debt-table__cell">
                                    {nameOf(expense.payerId)}
                                </td>
                                <td className="debt-table__cell">
                                    {participants(expense)}
                                </td>
                                <td className={moneyCell}>
                                    {euros(expense.amount)}
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            )}
        </section>
    );
};

export default ExpenseList;

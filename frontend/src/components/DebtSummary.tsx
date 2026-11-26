import { euros } from "../format";
import type { Debts } from "../types";

const headCell = "debt-table__cell debt-table__cell--head";
const moneyCell = "debt-table__cell debt-table__cell--money";

const balanceCell = (balance: number) => {
    if (balance > 0) return `${moneyCell} debt-table__cell--positive`;
    if (balance < 0) return `${moneyCell} debt-table__cell--negative`;
    return moneyCell;
};

const DebtSummary = ({ debts }: { debts: Debts }) => (
    <section className="card">
        <h2 className="card__title">Skolos</h2>
        <table className="debt-table">
            <thead>
                <tr>
                    <th className={headCell}>Narys</th>
                    <th className={`${headCell} debt-table__cell--money`}>
                        Sumokėjo
                    </th>
                    <th className={`${headCell} debt-table__cell--money`}>
                        Tenkanti dalis
                    </th>
                    <th className={`${headCell} debt-table__cell--money`}>
                        Balansas
                    </th>
                </tr>
            </thead>
            <tbody>
                {debts.members.map((member) => (
                    <tr key={member.memberId}>
                        <td className="debt-table__cell">{member.name}</td>
                        <td className={moneyCell}>{euros(member.paid)}</td>
                        <td className={moneyCell}>{euros(member.share)}</td>
                        <td className={balanceCell(member.balance)}>
                            {euros(member.balance)}
                        </td>
                    </tr>
                ))}
            </tbody>
        </table>

        <h2 className="card__title">Pervedimai</h2>
        {debts.transfers.length === 0 && (
            <p className="transfer-list__empty">Visi atsiskaitę.</p>
        )}
        <ul className="transfer-list">
            {debts.transfers.map((transfer) => (
                <li
                    key={`${transfer.fromId}-${transfer.toId}`}
                    className="transfer-list__item"
                >
                    <span>
                        {transfer.fromName} → {transfer.toName}
                    </span>
                    <span className="transfer-list__amount">
                        {euros(transfer.amount)}
                    </span>
                </li>
            ))}
        </ul>
    </section>
);

export default DebtSummary;

import { useState } from "react";
import type { Member, NewExpense } from "../types";

type Props = {
    members: Member[];
    onAddExpense: (expense: NewExpense) => Promise<boolean>;
};

const ExpenseForm = ({ members, onAddExpense }: Props) => {
    const [description, setDescription] = useState("");
    const [amount, setAmount] = useState("");
    const [payerId, setPayerId] = useState(String(members[0]?.id ?? ""));
    const [customSplit, setCustomSplit] = useState(false);
    const [shares, setShares] = useState<Record<number, string>>({});

    const buildExpense = () => {
        const expense: NewExpense = {
            payerId: Number(payerId),
            amount: amount === "" ? null : Number(amount),
            description
        };

        if (customSplit) {
            expense.shares = Object.fromEntries(
                members.map((member) => [
                    member.id,
                    Number(shares[member.id] || 0),
                ]),
            );
        }
        return expense;
    };

    const handleAdd = async () => {
        if (await onAddExpense(buildExpense())) {
            setDescription("");
            setAmount("");
            setShares({});
        }
    };

    return (
        <section className="card">
            <h2 className="card__title">Nauja išlaida</h2>
            <div className="form-row">
                <input
                    className="form-row__input"
                    value={description}
                    onChange={(e) => setDescription(e.target.value)}
                    placeholder="Aprašymas"
                />
                <input
                    className="form-row__input"
                    type="number"
                    step="0.01"
                    value={amount}
                    onChange={(e) => setAmount(e.target.value)}
                    placeholder="Suma €"
                />
                <span className="form-row__text">Kas sumokėjo:</span>
                <select
                    className="form-row__input"
                    value={payerId}
                    onChange={(e) => setPayerId(e.target.value)}
                >
                    {members.map((member) => (
                        <option key={member.id} value={member.id}>
                            {member.name}
                        </option>
                    ))}
                </select>
            </div>
            <div className="form-row">
                <label className="checkbox">
                    <input
                        type="checkbox"
                        checked={customSplit}
                        onChange={(e) => setCustomSplit(e.target.checked)}
                    />
                    <span>Nurodyti kiekvieno dalį</span>
                    <span className="checkbox__hint">
                        (nepažymėjus dalijama visiems po lygiai)
                    </span>
                </label>
            </div>
            {customSplit &&
                members.map((member) => (
                    <div key={member.id} className="form-row form-row--share">
                        <span className="form-row__label">{member.name}</span>
                        <input
                            className="form-row__input"
                            type="number"
                            step="0.01"
                            value={shares[member.id] ?? ""}
                            onChange={(e) =>
                                setShares({
                                    ...shares,
                                    [member.id]: e.target.value,
                                })
                            }
                            placeholder="0.00"
                        />
                    </div>
                ))}
            <button className="button" onClick={handleAdd}>
                Pridėti išlaidą
            </button>
        </section>
    );
};

export default ExpenseForm;

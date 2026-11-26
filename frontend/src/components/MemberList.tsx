import { useState } from "react";
import type { Member } from "../types";

type Props = {
    members: Member[];
    onAddMember: (name: string) => Promise<boolean>;
};

const MemberList = ({ members, onAddMember }: Props) => {
    const [name, setName] = useState("");

    const handleAdd = async () => {
        if (await onAddMember(name)) {
            setName("");
        }
    };

    return (
        <section className="card">
            <h2 className="card__title">Nariai</h2>
            <div className="form-row">
                {members.length === 0 ? (
                    <span className="chip-list__empty">Narių nėra</span>
                ) : (
                    <div className="chip-list">
                        {members.map((member) => (
                            <span key={member.id} className="chip-list__item">
                                {member.name}
                            </span>
                        ))}
                    </div>
                )}
            </div>
            <div className="form-row">
                <input
                    className="form-row__input"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    placeholder="Vardas"
                />
                <button className="button" onClick={handleAdd}>
                    Pridėti
                </button>
            </div>
        </section>
    );
};

export default MemberList;

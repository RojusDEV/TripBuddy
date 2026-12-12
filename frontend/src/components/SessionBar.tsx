import type { Session } from "../types";

type Props = {
    session: Session;
    onLogout: () => void;
};

const SessionBar = ({ session, onLogout }: Props) => (
    <section className="card session-bar">
        <span>
            <strong>{session.tenantName}</strong>
            <span className="form-row__text">
                {" "}
                · {session.username} ({session.role})
            </span>
        </span>
        <button className="button" onClick={onLogout}>
            Atsijungti
        </button>
    </section>
);

export default SessionBar;

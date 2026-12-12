import { useState, type FormEvent } from "react";

type Props = {
    onLogin: (username: string, password: string) => Promise<void>;
};

const LoginForm = ({ onLogin }: Props) => {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        setError("");
        try {
            await onLogin(username, password);
        } catch (e) {
            setError(e instanceof Error ? e.message : String(e));
        }
    };

    return (
        <form className="card" onSubmit={handleSubmit}>
            <h2 className="card__title">Prisijungimas</h2>
            <label className="form-row form-row--login">
                <span className="form-row__label">Naudotojas</span>
                <input
                    className="form-row__input"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    autoComplete="username"
                />
            </label>
            <label className="form-row form-row--login">
                <span className="form-row__label">Slaptažodis</span>
                <input
                    className="form-row__input"
                    type="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    autoComplete="current-password"
                />
            </label>
            {error && <p className="alert alert--error">{error}</p>}
            <button className="button">Prisijungti</button>
        </form>
    );
};

export default LoginForm;

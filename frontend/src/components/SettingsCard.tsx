import type { RemainderPolicy, TenantSettings } from "../types";

type Props = {
    settings: TenantSettings;
    onChange: (settings: TenantSettings) => void;
};

const SettingsCard = ({ settings, onChange }: Props) => (
    <section className="card">
        <h2 className="card__title">Kliento nustatymai</h2>
        <label className="form-row">
            <span className="form-row__label">Likęs centas tenka</span>
            <select
                className="form-row__input"
                value={settings.remainderPolicy}
                onChange={(e) =>
                    onChange({
                        remainderPolicy: e.target.value as RemainderPolicy,
                    })
                }
            >
                <option value="FIRST_MEMBERS">
                    pirmiesiems nariams sąraše
                </option>
                <option value="PAYER">išlaidos mokėtojui</option>
            </select>
        </label>
    </section>
);

export default SettingsCard;

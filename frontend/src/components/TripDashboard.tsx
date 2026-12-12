import type { Session } from "../types";
import { useTrips } from "../useTrips";
import TripPicker from "./TripPicker";
import SettingsCard from "./SettingsCard";
import MemberList from "./MemberList";
import ExpenseForm from "./ExpenseForm";
import ExpenseList from "./ExpenseList";
import DebtSummary from "./DebtSummary";

type Props = {
    session: Session;
    onSessionExpired: () => void;
};

const TripDashboard = ({ session, onSessionExpired }: Props) => {
    const {
        settings,
        trips,
        tripId,
        trip,
        expenses,
        debts,
        error,
        selectTrip,
        updateSettings,
        addMember,
        addExpense,
    } = useTrips(session.token, onSessionExpired);

    return (
        <>
            <TripPicker
                trips={trips}
                tripId={tripId}
                onTripChange={selectTrip}
            />
            {settings && (
                <SettingsCard
                    settings={settings}
                    canEdit={session.role === "ADMIN"}
                    onChange={updateSettings}
                />
            )}
            {error && <p className="alert alert--error">{error}</p>}
            {trip && expenses && debts && (
                <>
                    <MemberList
                        members={trip.members}
                        onAddMember={addMember}
                    />
                    <ExpenseForm
                        key={`${trip.id}-${trip.members.length}`}
                        members={trip.members}
                        onAddExpense={addExpense}
                    />
                    <ExpenseList members={trip.members} expenses={expenses} />
                    <DebtSummary debts={debts} />
                </>
            )}
        </>
    );
};

export default TripDashboard;

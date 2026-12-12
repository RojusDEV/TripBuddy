import { useState } from "react";
import { useTrips } from "./useTrips";
import TripPicker from "./components/TripPicker";
import SettingsCard from "./components/SettingsCard";
import MemberList from "./components/MemberList";
import ExpenseForm from "./components/ExpenseForm";
import ExpenseList from "./components/ExpenseList";
import DebtSummary from "./components/DebtSummary";

const App = () => {
    const [tenantId, setTenantId] = useState("1");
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
    } = useTrips(tenantId);

    return (
        <main className="app">
            <h1 className="app__title">TripBuddy</h1>
            <TripPicker
                tenantId={tenantId}
                onTenantChange={setTenantId}
                trips={trips}
                tripId={tripId}
                onTripChange={selectTrip}
            />
            {settings && (
                <SettingsCard settings={settings} onChange={updateSettings} />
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
        </main>
    );
};

export default App;

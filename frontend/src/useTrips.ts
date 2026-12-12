import { useEffect, useState } from "react";
import { SessionExpiredError, tripApi } from "./api";
import type {
    Debts,
    Expense,
    NewExpense,
    TenantSettings,
    Trip,
} from "./types";

type TripDetails = {
    trip: Trip;
    expenses: Expense[];
    debts: Debts;
};

export const useTrips = (token: string, onSessionExpired: () => void) => {
    const [settings, setSettings] = useState<TenantSettings | null>(null);
    const [trips, setTrips] = useState<Trip[]>([]);
    const [tripId, setTripId] = useState("");
    const [details, setDetails] = useState<TripDetails | null>(null);
    const [error, setError] = useState("");

    const api = tripApi(token);

    const tryAction = async (action: () => Promise<void>) => {
        setError("");
        try {
            await action();
            return true;
        } catch (e) {
            if (e instanceof SessionExpiredError) {
                onSessionExpired();
                return false;
            }
            setError(e instanceof Error ? e.message : String(e));
            return false;
        }
    };

    const loadTenant = async () => {
        setSettings(null);
        const [settings, trips] = await Promise.all([
            api.getSettings(),
            api.listTrips(),
        ]);
        setSettings(settings);
        setTrips(trips);
    };

    const openTrip = async (id: string) => {
        setTripId(id);
        setDetails(null);
        if (!id) return;
        const [trip, expenses, debts] = await Promise.all([
            api.getTrip(id),
            api.getExpenses(id),
            api.getDebts(id),
        ]);
        setDetails({ trip, expenses, debts });
    };

    const changeTrip = (change: () => Promise<unknown>) =>
        tryAction(async () => {
            await change();
            await openTrip(tripId);
        });

    useEffect(() => {
        openTrip("");
        tryAction(loadTenant);
    }, [token]);

    return {
        settings,
        trips,
        tripId,
        trip: details?.trip,
        expenses: details?.expenses,
        debts: details?.debts,
        error,
        selectTrip: (id: string) => tryAction(() => openTrip(id)),
        updateSettings: (settings: TenantSettings) =>
            changeTrip(async () =>
                setSettings(await api.updateSettings(settings)),
            ),
        addMember: (name: string) => changeTrip(() => api.addMember(tripId, name)),
        addExpense: (expense: NewExpense) =>
            changeTrip(() => api.addExpense(tripId, expense)),
    };
};

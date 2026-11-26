import { useEffect, useState } from "react";
import { tripApi } from "./api";
import type { Debts, Expense, NewExpense, Trip } from "./types";

type TripDetails = {
    trip: Trip;
    expenses: Expense[];
    debts: Debts;
};

export const useTrips = (tenantId: string) => {
    const [trips, setTrips] = useState<Trip[]>([]);
    const [tripId, setTripId] = useState("");
    const [details, setDetails] = useState<TripDetails | null>(null);
    const [error, setError] = useState("");

    const api = tripApi(tenantId);

    const tryAction = async (action: () => Promise<void>) => {
        setError("");
        try {
            await action();
            return true;
        } catch (e) {
            setError(e instanceof Error ? e.message : String(e));
            return false;
        }
    };

    const loadTrips = async () => setTrips(await api.listTrips());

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
        tryAction(loadTrips);
    }, [tenantId]);

    return {
        trips,
        tripId,
        trip: details?.trip,
        expenses: details?.expenses,
        debts: details?.debts,
        error,
        selectTrip: (id: string) => tryAction(() => openTrip(id)),
        addMember: (name: string) => changeTrip(() => api.addMember(tripId, name)),
        addExpense: (expense: NewExpense) =>
            changeTrip(() => api.addExpense(tripId, expense)),
    };
};

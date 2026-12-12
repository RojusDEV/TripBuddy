import type {
    Debts,
    Expense,
    NewExpense,
    Session,
    TenantSettings,
    Trip,
} from "./types";

export class SessionExpiredError extends Error {}

const request = async <T>(
    token: string | null,
    path: string,
    method = "GET",
    body?: unknown,
): Promise<T> => {
    const response = await fetch("/api" + path, {
        method,
        headers: {
            "Content-Type": "application/json",
            ...(token && { Authorization: `Bearer ${token}` }),
        },
        body: body === undefined ? undefined : JSON.stringify(body),
    });
    const data = await response.json().catch(() => null);

    if (response.status === 401 && token) {
        throw new SessionExpiredError(data?.detail);
    }
    if (!response.ok) {
        throw new Error(data?.detail ?? `Klaida ${response.status}`);
    }
    return data;
};

export const login = (username: string, password: string) =>
    request<Session>(null, "/auth/login", "POST", { username, password });

const authorizedClient = (token: string) => ({
    get: <T>(path: string) => request<T>(token, path),
    post: <T>(path: string, body: unknown) =>
        request<T>(token, path, "POST", body),
    put: <T>(path: string, body: unknown) =>
        request<T>(token, path, "PUT", body),
});

const tripPath = (id: string, resource = "") => `/trips/${id}${resource}`;

export const tripApi = (token: string) => {
    const { get, post, put } = authorizedClient(token);

    return {
        getSettings: () => get<TenantSettings>("/settings"),
        updateSettings: (settings: TenantSettings) =>
            put<TenantSettings>("/settings", settings),
        listTrips: () => get<Trip[]>("/trips"),
        getTrip: (id: string) => get<Trip>(tripPath(id)),
        getExpenses: (id: string) => get<Expense[]>(tripPath(id, "/expenses")),
        getDebts: (id: string) => get<Debts>(tripPath(id, "/debts")),
        addMember: (id: string, name: string) =>
            post<Trip>(tripPath(id, "/members"), { name }),
        addExpense: (id: string, expense: NewExpense) =>
            post<unknown>(tripPath(id, "/expenses"), expense),
    };
};

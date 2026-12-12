import type {
    Debts,
    Expense,
    NewExpense,
    TenantSettings,
    Trip,
} from "./types";

const request = async <T>(
    tenantId: string,
    path: string,
    method = "GET",
    body?: unknown,
): Promise<T> => {
    const response = await fetch("/api" + path, {
        method,
        headers: {
            "X-Tenant-Id": tenantId,
            "Content-Type": "application/json",
        },
        body: body === undefined ? undefined : JSON.stringify(body),
    });
    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.detail ?? `Klaida ${response.status}`);
    }
    return data;
};

const tenantClient = (tenantId: string) => ({
    get: <T>(path: string) => request<T>(tenantId, path),
    post: <T>(path: string, body: unknown) =>
        request<T>(tenantId, path, "POST", body),
    put: <T>(path: string, body: unknown) =>
        request<T>(tenantId, path, "PUT", body),
});

const tripPath = (id: string, resource = "") => `/trips/${id}${resource}`;

export const tripApi = (tenantId: string) => {
    const { get, post, put } = tenantClient(tenantId);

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

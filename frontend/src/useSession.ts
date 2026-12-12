import { useState } from "react";
import { login } from "./api";
import type { Session } from "./types";

const STORAGE_KEY = "tripbuddy-session";

const storedSession = (): Session | null => {
    const stored = sessionStorage.getItem(STORAGE_KEY);
    return stored ? JSON.parse(stored) : null;
};

export const useSession = () => {
    const [session, setSession] = useState(storedSession);

    return {
        session,
        login: async (username: string, password: string) => {
            const newSession = await login(username, password);
            sessionStorage.setItem(STORAGE_KEY, JSON.stringify(newSession));
            setSession(newSession);
        },
        logout: () => {
            sessionStorage.removeItem(STORAGE_KEY);
            setSession(null);
        },
    };
};

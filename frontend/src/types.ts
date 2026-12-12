export type Session = {
    token: string;
    username: string;
    tenantName: string;
    role: "ADMIN" | "USER";
};

export type Member = {
    id: number;
    name: string;
};

export type Trip = {
    id: number;
    name: string;
    members: Member[];
};

export type MemberBalance = {
    memberId: number;
    name: string;
    paid: number;
    share: number;
    balance: number;
};

export type Transfer = {
    fromId: number;
    fromName: string;
    toId: number;
    toName: string;
    amount: number;
};

export type Debts = {
    members: MemberBalance[];
    transfers: Transfer[];
};

export type Expense = {
    id: number;
    payerId: number;
    amount: number;
    description: string | null;
    shares: Record<number, number | null>;
};

export type RemainderPolicy = "FIRST_MEMBERS" | "PAYER";

export type TenantSettings = {
    remainderPolicy: RemainderPolicy;
};

export type NewExpense = {
    payerId: number;
    amount: number | null;
    description: string;
    shares?: Record<number, number>;
};

import { type LoginRequest, type CurrentUser } from "../../../types";
import { type ReactNode } from "react";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import { authApi } from "../api/authApi";
import { currentUserQuery } from "../api/currentUserQuery";
import { toast } from "sonner";
import { AuthContext } from "./AuthContext";

interface AuthProviderProps {
    children: ReactNode
}

export const AuthProvider = ({children} : AuthProviderProps) => {
    const queryClient = useQueryClient();

    const { data, isPending } = useQuery(currentUserQuery);

    const login = async (credentials: LoginRequest) => {
        const userData = await authApi.login(credentials);
        toast.success("Login successful");
        queryClient.setQueryData<CurrentUser | null>(currentUserQuery.queryKey, userData);
    };

    const logout = async () => {
        try {
            await authApi.logout();
        } finally {
            queryClient.setQueryData<CurrentUser | null>(currentUserQuery.queryKey, null);            // drop all other cached data so the next login does not see the previous user's data
            queryClient.removeQueries({
                predicate: (query) => query.queryKey[0] !== currentUserQuery.queryKey[0],
            });
        }
    };

    return (
        <AuthContext.Provider value = {{user: data ?? null, isLoading: isPending, login, logout}}>
            {children}
        </AuthContext.Provider>
    );
};

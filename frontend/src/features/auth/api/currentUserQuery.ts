import { queryOptions } from "@tanstack/react-query";
import { authApi } from "./authApi";
import { type CurrentUser } from "../../../types";

// Single source for the "me" query: AuthProvider and MyProfilePage share one cache entry.
export const currentUserQuery = queryOptions({
    queryKey: ["me"] as const,
    queryFn: async (): Promise<CurrentUser | null> => {
        try {
            return await authApi.getCurrentUser();
        } catch {
            // 401 = not logged in; treated as valid state, not an error
            return null;
        }
    },
    retry: false,
});

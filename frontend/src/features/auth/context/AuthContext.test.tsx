import { describe, it, expect } from "vitest";
import { server } from "../../../test/setup";
import { act, renderHook, waitFor } from "@testing-library/react";
import { AuthProvider } from "./AuthProvider";
import { useAuth } from "../hooks/useAuth";
import { http, HttpResponse } from "msw";
import type { ErrorResponse } from "../../../types";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import type { ReactNode } from "react";

// fresh client per test so cached "me" data does not leak between tests
const createWrapper = () => {
    const queryClient = new QueryClient({
        defaultOptions: { queries: { retry: false } },
    });
    return ({ children }: { children: ReactNode }) => (
        <QueryClientProvider client={queryClient}>
            <AuthProvider>{children}</AuthProvider>
        </QueryClientProvider>
    );
};

describe("AuthContext Test", () => {
    it("loads user data using 'me' endpoint", async () => {
        const { result } = renderHook(() => useAuth(), { wrapper: createWrapper() });

        await waitFor(() => {
            expect(result.current.isLoading).toBe(false);
        });

        expect(result.current.user).not.toBeNull();
        expect(result.current.user?.id).toBe("uniqueUIID");
        expect(result.current.user?.email).toBe("john.doe@example.com");
        expect(result.current.user?.username).toBe("johndoe");
        expect(result.current.user?.roles).toContain("STUDENT");
    });

    it("sets user to 'null' when '/me' returns 401", async () => {
        server.use(
            http.get('**/api/v1/users/me', () => {
                const response: ErrorResponse = {
                    status: 401,
                    message: "Invalid login data or expired token",
                    timestamp: new Date().toISOString(),
                };
                return HttpResponse.json(response, { status: 401 });
            })
        );

        const { result } = renderHook(() => useAuth(), { wrapper: createWrapper() });
        await waitFor(() => {
            expect(result.current.isLoading).toBe(false);
        });

        expect(result.current.user).toBeNull();

    });

    it("sets user to null after logout", async () => {
        const { result } = renderHook(() => useAuth(), { wrapper: createWrapper() });
        await waitFor(() => {
            expect(result.current.user).not.toBeNull();
        });

        await act(async () => {
            await result.current.logout();
        });

        // TanStack batches observer notifications asynchronously, so wait for the re-render
        await waitFor(() => {
            expect(result.current.user).toBeNull();
        });
    });
});

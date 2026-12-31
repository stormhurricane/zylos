import { describe, it, expect } from "vitest";
import { render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { AuthProvider } from "../../auth/context/AuthProvider";
import { PublicProfilePage } from "./PublicProfilePage";

// AuthProvider loads "me" first; waiting for the name ensures auth is resolved before asserting.
const renderPage = (userId: string) => {
    const queryClient = new QueryClient({
        defaultOptions: { queries: { retry: false } },
    });
    return render(
        <QueryClientProvider client={queryClient}>
            <AuthProvider>
                <MemoryRouter initialEntries={[`/profile/${userId}`]}>
                    <Routes>
                        <Route path="/profile/:userId" element={<PublicProfilePage />} />
                    </Routes>
                </MemoryRouter>
            </AuthProvider>
        </QueryClientProvider>
    );
};

describe("PublicProfilePage", () => {
    it("shows another user's profile without the 'My Profile' link", async () => {
        renderPage("otherUserID");

        expect(await screen.findByText("@johndoe")).toBeInTheDocument();
        expect(screen.queryByRole("link", { name: "My Profile" })).not.toBeInTheDocument();
    });

    it("shows 'My Profile' link when viewing own profile", async () => {
        renderPage("uniqueUIID");

        expect(await screen.findByRole("link", { name: "My Profile" })).toHaveAttribute(
            "href",
            "/profile"
        );
    });

    it("shows error message when the profile does not exist", async () => {
        renderPage("missing");

        expect(await screen.findByText("Profile not found")).toBeInTheDocument();
        expect(screen.getByText("User with ID missing does not exist.")).toBeInTheDocument();
    });
});

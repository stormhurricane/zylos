import { describe, it, expect } from "vitest";
import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { http, HttpResponse } from "msw";
import { server } from "../../../test/setup";
import { MyProfilePage } from "./MyProfilePage";

const renderPage = () => {
    const queryClient = new QueryClient({
        defaultOptions: { queries: { retry: false } },
    });
    return render(
        <QueryClientProvider client={queryClient}>
            <MemoryRouter>
                <MyProfilePage />
            </MemoryRouter>
        </QueryClientProvider>
    );
};

describe("MyProfilePage", () => {
    it("shows the current user's profile and a link to the public profile", async () => {
        renderPage();

        expect(await screen.findByText("@johndoe")).toBeInTheDocument();
        expect(screen.getByText("John Doe")).toBeInTheDocument();
        expect(screen.getByRole("link", { name: "Public Profile" })).toHaveAttribute(
            "href",
            "/profile/uniqueUIID"
        );
    });

    it("shows error message when the current user cannot be loaded", async () => {
        server.use(
            http.get("**/api/v1/users/me", () =>
                HttpResponse.json({ status: 500, message: "boom", timestamp: "" }, { status: 500 })
            )
        );

        renderPage();

        expect(await screen.findByText("Profile not found")).toBeInTheDocument();
        expect(screen.getByText("User data cannot be loaded.")).toBeInTheDocument();
    });
});

import { describe, it, expect } from "vitest";
import { http, HttpResponse } from "msw";
import { server } from "../test/setup";
import { apiClient } from "./setupClient";
import { ApiError } from "./apiErrors";

describe("apiClient", () => {
    it("returns parsed JSON on success", async () => {
        server.use(
            http.get("**/api/test", () => HttpResponse.json({ ok: true }, { status: 200 }))
        );

        await expect(apiClient<{ ok: boolean }>("test")).resolves.toEqual({ ok: true });
    });

    it("returns empty object on 204", async () => {
        server.use(
            http.post("**/api/test", () => new HttpResponse(null, { status: 204 }))
        );

        await expect(apiClient("test", { method: "POST" })).resolves.toEqual({});
    });

    it("throws ApiError using status and message from JSON error body", async () => {
        server.use(
            http.get("**/api/test", () =>
                HttpResponse.json(
                    { status: 401, message: "Invalid login data or expired token", timestamp: "2026-01-01T00:00:00Z" },
                    { status: 401 }
                )
            )
        );

        const request = apiClient("test");

        await expect(request).rejects.toBeInstanceOf(ApiError);
        await expect(request).rejects.toMatchObject({
            status: 401,
            message: "Invalid login data or expired token",
        });
    });

    it("falls back to HTTP status when error body is not JSON", async () => {
        server.use(
            http.get("**/api/test", () => HttpResponse.text("<html>Bad Gateway</html>", { status: 502 }))
        );

        const request = apiClient("test");

        await expect(request).rejects.toBeInstanceOf(ApiError);
        await expect(request).rejects.toMatchObject({ status: 502 });
    });

    it("falls back to HTTP status when error body is empty", async () => {
        server.use(
            http.get("**/api/test", () => new HttpResponse(null, { status: 500 }))
        );

        const request = apiClient("test");

        await expect(request).rejects.toBeInstanceOf(ApiError);
        await expect(request).rejects.toMatchObject({ status: 500 });
    });
});

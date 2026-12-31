import { describe, it, expect } from "vitest";
import { http, HttpResponse } from "msw";
import { server } from "../../../test/setup";
import { userApi } from "./userApi";
import { ApiError } from "../../../api/apiErrors";

describe("userApi", () => {
    it("getPublicProfile returns the profile for the given id", async () => {
        await expect(userApi.getPublicProfile("uniqueUIID")).resolves.toMatchObject({
            id: "uniqueUIID",
            username: "johndoe",
        });
    });

    it("getPublicProfile throws ApiError with status 404 for unknown id", async () => {
        const request = userApi.getPublicProfile("missing");

        await expect(request).rejects.toBeInstanceOf(ApiError);
        await expect(request).rejects.toMatchObject({ status: 404 });
    });

    it("getPublicProfile requests the users endpoint with the id", async () => {
        let requestedPath = "";
        server.use(
            http.get("**/api/v1/users/:id", ({ request, params }) => {
                requestedPath = new URL(request.url).pathname;
                return HttpResponse.json({ id: params.id }, { status: 200 });
            })
        );

        await userApi.getPublicProfile("abc-123");

        expect(requestedPath).toBe("/api/v1/users/abc-123");
    });
});

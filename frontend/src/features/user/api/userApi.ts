// /users/me oder /users/:id 
import { apiClient } from "../../../api/setupClient";
import { type UserPublicResponse, type UserPrivateResponse } from "../../../types/index";

export const userApi = {
    getPublicProfile: async (id: string): Promise<UserPublicResponse> => {
        return apiClient<UserPublicResponse>(`v1/users/${id}`, {
            method: "GET"
        });
    },

    getPrivateProfile: async (): Promise<UserPrivateResponse> => {
        return apiClient<UserPrivateResponse>('v1/users/me', {
            method: "GET"
        });
    }
};
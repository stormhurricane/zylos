import { apiClient } from "../../../api/setupClient";
import { type LoginRequest, type RegisterRequest, type CurrentUser } from "../../../types/index";

export const authApi = {
    getCurrentUser: async (): Promise<CurrentUser> => {
        return apiClient<CurrentUser>("v1/users/me", {
            method: "GET"
        });
    },

    register: async (formData: RegisterRequest): Promise<void> => {
        return apiClient<void>("v1/auth/register", {
            method: "POST",
            body: JSON.stringify(formData)
        });
    },

    login: async (credentials: LoginRequest): Promise<CurrentUser> => {
        return apiClient<CurrentUser>("v1/auth/login", {
            method: "POST",
            body: JSON.stringify(credentials)
        });
    },

    logout: async (): Promise<void> => {
        return apiClient<void>("v1/auth/logout", {
            method: "POST"
        });
    }
}
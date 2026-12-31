import { type LoginRequest, type CurrentUser } from "../../../types";
import { createContext } from "react";

export interface AuthContextType {
    user: CurrentUser | null,
    isLoading: boolean,
    login: (credentials: LoginRequest) => Promise<void>,
    logout: () => Promise<void>
};

export const AuthContext = createContext<AuthContextType | undefined>(undefined);
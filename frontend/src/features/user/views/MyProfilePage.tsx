import { PublicProfileComponent } from "../components/PublicProfileComponent";
import { userApi } from "../api/userApi";
import { useEffect, useState } from "react";
import type { UserPrivateResponse } from "../../../types";
import { NavLink } from "react-router-dom";
import { LoadingSpinner } from "../../../layouts/components/LoadingSpinner";
import { ErrorMessage } from "../../../layouts/components/ErrorMessage";

export const MyProfilePage = () => {
    const [userData, setUserData] = useState<UserPrivateResponse | null>(null);
    const [isLoading, setIsLoading] = useState<boolean>(true);
    const [error, setError] = useState(false);

    useEffect(() => {
        userApi.getPrivateProfile()
        .then(data => {
            setUserData(data);
            setIsLoading(false);
        })
        .catch(err => {
            setError(true);
            setIsLoading(false);
        });
    }, []);

    if (isLoading) {
        return <LoadingSpinner/>;
    }

    if(error || !userData) {
        return <ErrorMessage title="Profile not found" message={`User data cannot be loaded.`} />;
    }
    return (
        <div className="w-full max-w-xl mx-auto px-4 py-8 space-y-6">
            <div className="flex justify-between items-center">
                {userData?.id && (
                    <NavLink
                        to={`/profile/${userData.id}`}
                        className="inline-flex items-center px-4 py-2 text-sm font-medium text-content-primary bg-surface border border-border-subtle rounded-brand shadow-card hover:bg-surface-elevated transition-colors focus:outline-none focus:ring-2 focus:ring-brand-primary"                    
                    >
                        Public Profile
                    </NavLink>
                )}
            </div>

                <PublicProfileComponent
                    firstName = {userData?.firstName || "" }
                    lastName = {userData?.lastName || "" }
                    avatarUrl = {userData?.avatarUrl || "" }
                    username = {userData?.username || "" }
                />
        </div>
    );
};
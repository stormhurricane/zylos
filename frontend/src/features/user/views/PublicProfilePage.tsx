import { NavLink, useParams } from "react-router-dom";
import { PublicProfileComponent } from "../components/PublicProfileComponent";
import { userApi } from "../api/userApi";
import { useEffect, useState } from "react";
import { type UserPublicResponse } from "../../../types";
import { useAuth } from "../../../auth/hooks/useAuth";
import { LoadingSpinner } from "../../../layouts/components/LoadingSpinner";
import { ErrorMessage } from "../../../layouts/components/ErrorMessage";

export const PublicProfilePage = () => {
    const { userId } = useParams<{ userId: string }>();

    const { user } = useAuth();
    const [userData, setUserData] = useState<UserPublicResponse | null>(null);
    const [isLoading, setIsLoading] = useState<boolean>(true);
    const [error, setError] = useState(false);

    useEffect(() => {
        if(!userId) {
            setError(true);
            setIsLoading(false);
            return;
        }

        setIsLoading(true);
        setError(false);

        userApi.getPublicProfile(userId as string)
        .then(data => {
            setUserData(data)
            setIsLoading(false);
        }).catch(err => {
            setError(true);
            setIsLoading(false);
        }); 
    }, [userId]);

    if (isLoading) {
        return <LoadingSpinner/>;
    }

    if(error || !userData) {
        return <ErrorMessage title="Profile not found" message={`User with ID ${userId} does not exist.`} />;
    }

    const isOwnProfile = user?.id === userId;

    return (
        <div className="w-full max-w-xl mx-auto px-4 py-8 space-y-6">           
            {isOwnProfile && (
                <div className="flex justify-end">
                    <NavLink 
                            to="/profile"
                            className="inline-flex items-center px-4 py-2 text-sm font-medium text-content-primary bg-surface border border-border-subtle rounded-brand shadow-card hover:bg-surface-elevated transition-colors focus:outline-none focus:ring-2 focus:ring-brand-primary"
                        >
                            My Profile
                    </NavLink>
                </div>
            )}
            <PublicProfileComponent
                firstName = {userData?.firstName || "" }
                lastName = {userData?.lastName || "" }
                avatarUrl = {userData?.avatarUrl || "" }
                username = {userData?.username || "" }
            />
        </div>
    );
};
import { PublicProfileComponent } from "../components/PublicProfileComponent";
import { authApi } from "../../../auth/api/authApi";
import { NavLink } from "react-router-dom";
import { LoadingSpinner } from "../../../components/common/LoadingSpinner";
import { ErrorMessage } from "../../../components/common/ErrorMessage";
import { useQuery } from "@tanstack/react-query";

export const MyProfilePage = () => {

    const { data: userData, isLoading, isError } = useQuery({
        queryKey: ["privateProfile"],
        queryFn: () => authApi.getCurrentUser()
    })

    if (isLoading) {
        return <LoadingSpinner/>;
    }

    if(isError || !userData) {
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
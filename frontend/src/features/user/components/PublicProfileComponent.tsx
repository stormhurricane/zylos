import { ProfilePicture } from "../../../layouts/components/ProfilePicture";

interface PublicProfileComponentProps {
    firstName: string;
    lastName: string;
    avatarUrl?: string;
    username: string;
}

export const PublicProfileComponent = ({
    firstName,
    lastName,
    avatarUrl,
    username
}: PublicProfileComponentProps) => {

    const fullName = `${firstName} ${lastName}`;

    return (
        <section className="w-full max-w-md mx-auto bg-surface border border-border-subtle rounded-brand shadow-card p-6 sm:p-8">
            <div className="flex flex-col items-center text-center">       
                <div className="mb-4 ring-2 ring-brand-primary/30 ring-offset-2 ring-offset-surface rounded-full">                    
                    <ProfilePicture 
                        avatarUrl={avatarUrl}
                        name={fullName}
                        size="lg"
                    />
                </div>     

                <h2 className="text-xl font-bold text-content-primary tracking-tight">                    
                    {fullName}
                </h2>    

            <p className="mt-1 text-sm font-medium text-content-muted">                    
                @{username}
            </p>
            </div>
        </section>
    );
};
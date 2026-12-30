import { useState } from "react";

interface ProfilePictureProps {
    avatarUrl?: string;
    name: string;
    size?: "sm" | "md" | "lg";
};

export const ProfilePicture = ({ avatarUrl, name, size = "md"}: ProfilePictureProps) => {
    const [hasError, setHasError] = useState(false);

    const sizeClasses = {
        sm: "w-8 h-8 text-xs",
        md: "w-10 h-10 text-sm",
        lg: "w-16 h-16 text-lg"
    }[size];

    if(avatarUrl && !hasError) {
        return (
            <img 
                src={avatarUrl}
                alt={name}
                onError={() => setHasError(true)}
                className={`${sizeClasses} rounded-full object-cover select-none`}
            />
        );
    }

    // Fallback to initials
    const initials = name
        .split(" ")
        .map((n) => n[0])
        .join('')
        .slice(0, 2)
        .toUpperCase();

    return (
        <div
            className={`${sizeClasses} rounded-full bg-slate-700 text-white flex items-center justify-center font-bold select-none`}        
        >
            {initials || "?"}
        </div>
    );
};

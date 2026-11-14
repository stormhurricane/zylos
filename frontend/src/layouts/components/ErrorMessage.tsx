interface ErrorMessageProps {
    title: string;
    message: string;
}

export const ErrorMessage = ({ title, message }: ErrorMessageProps) => {
    return (
        <div className="p-8 text-center border border-status-error bg-surface rounded-brand shadow-card">
            <h2 className="text-lg font-bold text-status-error">{title}</h2>
            <p className="text-content-secondary mt-1">{message}</p>
        </div>
    );  
};
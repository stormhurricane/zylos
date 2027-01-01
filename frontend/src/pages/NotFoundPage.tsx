import { Link } from 'react-router-dom';

export function NotFoundPage() {
    return (
        <div className="flex flex-col items-center justify-center min-h-[70vh] text-center px-4 bg-surface-app text-content-primary transition-colors">
            <h1 className="text-7xl font-extrabold mb-4 text-brand-primary">
                404
            </h1>
            
            <h2 className="text-2xl font-semibold mb-2 text-content-primary">
                Page Not Found
            </h2>
            
            <p className="max-w-md mb-8 text-content-muted">
                The page you are looking for might have been removed, had its name changed, or is temporarily unavaiable.
            </p>
            
            <Link 
                to="/" 
                className="px-6 py-3 font-medium bg-brand-primary text-white rounded-brand shadow-card transition-all duration-150 hover:opacity-90"
            >
                Back to Home
            </Link>
        </div>
    );
}
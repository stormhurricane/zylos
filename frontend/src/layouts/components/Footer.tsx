import { Link } from "react-router-dom";

export const Footer = () => {
    return (
        <footer className="w-full border-t border-border-subtle bg-surface/50 py-4">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 flex flex-col sm:flex-row justify-between items-center gap-2 text-xs text-content-muted">
                <span>© {new Date().getFullYear()} Zylos. All rights reserved.</span>

                <nav className="flex gap-4">
                    <Link to="/imprint" className="hover:text-content-primary">Imprint</Link>
                    <Link to="/privacy" className="hover:text-content-primary">Privacy</Link>
                </nav>
            </div>
        </footer>
    );
};

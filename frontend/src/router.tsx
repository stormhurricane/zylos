import { createBrowserRouter, Navigate, } from 'react-router-dom';
import { Login } from './auth/components/Login';
import { Register } from './auth/components/Register';
import { ProtectedRoute } from './auth/guards/ProtectedRoute';
import { Dashboard } from './features/dashboard/pages/Dashboard';
import { AppLayout } from './layouts/AppLayout';
import { AuthLayout } from './layouts/AuthLayout';
import { NotFoundPage } from './pages/NotFoundPage';
import { ImprintPage } from './pages/ImprintPage';
import { PrivacyPage } from './pages/PrivacyPage';
import { MyProfilePage } from './features/user/views/MyProfilePage';
import { PublicProfilePage } from './features/user/views/PublicProfilePage';

const router = createBrowserRouter([
    { 
        path: "/",
        children: [
            { index: true, element: <Navigate to="login" replace /> },
            {
                element: <AuthLayout/>,
                children: [
                    { path: "login", element: <Login /> },
                    { path: "register", element: <Register /> },
                ]
            },

            {
                element: <ProtectedRoute/>,
                children: [
                    {
                        element: <AppLayout/>,
                        children: [
                            { path: "home", element: <Dashboard/>},
                            { path: "profile", element: <MyProfilePage/>},
                            { path: "profile/:userId", element: <PublicProfilePage/>}
                        ]
                    },
                ]
            },
            { path: "imprint", element: <ImprintPage /> },
            { path: "privacy", element: <PrivacyPage /> },
            { path: "*", element: <NotFoundPage /> }
        ]
    }
]);

export default router;
import { http, HttpResponse } from 'msw';
import { type CurrentUser, type UserPublicResponse } from '../types';


const RegisterHandler = http.post('**/api/v1/auth/register',
    () => {
        return HttpResponse.json(null, {status: 204});
    }
);

const MeHandler = http.get('**/api/v1/users/me',
    () => {
        const userResponse : CurrentUser = {
            id: "uniqueUIID",
            firstName: "John",
            lastName: "Doe",
            username: "johndoe",
            email: "john.doe@example.com",
            roles: ["STUDENT"]
        };
        return HttpResponse.json(userResponse, { status: 200 });
    }
);

const LoginHandler = http.post("**/api/v1/auth/login", 
    () => {
        const userResponse: CurrentUser = {
            id: "uniqueUIID",
            username: "johndoe",
            email: "john.doe@example.com",
            roles: ["STUDENT"] 
        };
        return HttpResponse.json(userResponse, { status: 200 });
    }
);

// Unknown ids return 404 so tests can cover the "profile not found" path.
const PublicProfileHandler = http.get('**/api/v1/users/:id',
    ({ params }) => {
        if (params.id !== "uniqueUIID" && params.id !== "otherUserID") {
            return HttpResponse.json(
                { status: 404, message: "User not found", timestamp: new Date().toISOString() },
                { status: 404 }
            );
        }
        const userResponse: UserPublicResponse = {
            id: params.id as string,
            firstName: "John",
            lastName: "Doe",
            username: "johndoe",
        };
        return HttpResponse.json(userResponse, { status: 200 });
    }
);

const LogoutHandler = http.post("**/api/v1/auth/logout",
    () => new HttpResponse(null, { status: 204 })
);

export const handlers = [
    RegisterHandler,
    MeHandler,
    PublicProfileHandler,
    LoginHandler,
    LogoutHandler
];


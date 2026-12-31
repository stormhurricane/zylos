import { http, HttpResponse } from 'msw';
import { type CurrentUser } from '../types';


const RegisterHandler = http.post('**/api/v1/auth/register',
    () => {
        return HttpResponse.json(null, {status: 204});
    }
);

const MeHandler = http.get('**/api/v1/users/me',
    () => {
        const userResponse : CurrentUser = {
            id: "uniqueUIID",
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

const LogoutHandler = http.post("**/api/v1/auth/logout",
    () => new HttpResponse(null, { status: 204 })
);

export const handlers = [
    RegisterHandler,
    MeHandler,
    LoginHandler,
    LogoutHandler
];


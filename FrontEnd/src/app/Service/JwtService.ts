import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

@Injectable({
    providedIn: 'root'
})
export class JwtService {
    private readonly TOKEN_KEY = 'jwt_token';
    private readonly EXPIRY_KEY = 'jwt_token_expiry';
    private readonly USER_ID_KEY = 'jwt_user_id';
    private readonly REFRESH_URL = 'http://localhost:8083/auth/employee/refreshToken';

    constructor(private http: HttpClient) {}

    // 存储JWT和过期时间
    storeToken(token: string, durationMs: number, uid: number) {
        localStorage.setItem(this.TOKEN_KEY, token);
        localStorage.setItem(this.EXPIRY_KEY, String(Date.now() + Number(durationMs)));
        localStorage.setItem(this.USER_ID_KEY, uid.toString());
    }

    // 读取JWT
    getToken(): string | null {
        return localStorage.getItem(this.TOKEN_KEY);
    }

    // 读取过期时间
    getTokenExpiry(): string | null {
        return localStorage.getItem(this.EXPIRY_KEY);
    }

    // 读取用户ID
    getUserId(): number | null {
        const userId = localStorage.getItem(this.USER_ID_KEY);
        return userId ? parseInt(userId, 10) : null;
    }

    isTokenValid(): boolean {
        return !!this.getToken() && Number(this.getTokenExpiry()) > Date.now();
    }

    checkAndRefreshToken(): Observable<boolean> {
        const token = this.getToken();
        if (!token || !this.isTokenValid()) return of(false);
        if (Number(this.getTokenExpiry()) - Date.now() > 30 * 60 * 1000) return of(true);
        return this.http.post<{data: {token: string, expiration: number, employee: {id: number}}}>(
            this.REFRESH_URL, {}, { headers: {Authorization: 'Bearer ' + token} }
        ).pipe(
            map(({data}) => {
                if (this.getToken() !== token || !data?.token || !data.employee || !(data.expiration > 0)) return false;
                this.storeToken(data.token, data.expiration, data.employee.id);
                return true;
            }),
            catchError(error => {
                if (error.status === 401 && this.getToken() === token) this.logout();
                return of(false);
            })
        );
    }

    // 清除JWT
    logout(): void {
        localStorage.removeItem(this.TOKEN_KEY);
        localStorage.removeItem(this.EXPIRY_KEY);
        localStorage.removeItem(this.USER_ID_KEY);
    }
}

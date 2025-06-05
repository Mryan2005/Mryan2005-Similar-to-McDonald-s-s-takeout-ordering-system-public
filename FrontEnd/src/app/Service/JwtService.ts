import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

@Injectable({
    providedIn: 'root'
})
export class JwtService {
    private readonly TOKEN_KEY = 'jwt_token';
    private readonly EXPIRY_KEY = 'jwt_token_expiry';
    private readonly USER_ID_KEY = 'jwt_user_id';
    private readonly REFRESH_URL = 'http://localhost:8083/auth/refreshToken';

    constructor(private http: HttpClient) {}

    // 存储JWT和过期时间
    storeToken(token: string, expiry: string, uid: number) {
        localStorage.setItem(this.TOKEN_KEY, token);
        localStorage.setItem(this.EXPIRY_KEY, expiry);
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

    // 判断JWT是否有效
    isTokenValid(): boolean {
        const expiry = this.getTokenExpiry();
        if (!expiry) return false;

        return new Date(expiry) > new Date();
    }

    // 判断是否剩余5天并自动更新
    checkAndRefreshToken(): Observable<boolean> | void {
        const expiry = this.getTokenExpiry();
        if (!expiry) return of(false);

        const expiryDate = new Date(expiry);
        const now = new Date();
        const fiveDaysFromNow = new Date(now.getTime() + 5 * 24 * 60 * 60 * 1000);

        if (expiryDate <= fiveDaysFromNow && expiryDate > now) {
            return this.refreshToken();
        }

        return of(this.isTokenValid());
    }

    // 检测JWT是否过期
    checkToken(): Observable<boolean> | void {
        const token = this.getToken();
        if (!token) return of(false);

        const expiry = this.getTokenExpiry();
        if (!expiry) return of(false);

        const now = new Date();
        const expiryDate = new Date(expiry);

        // 如果当前时间��过过期时间，返回false
        if (now >= expiryDate) {
            return of(false);
        }

        // 如果还有5天以上的有效期，直接返回true
        if (expiryDate > new Date(now.getTime() + 5 * 24 * 60 * 60 * 1000)) {
            return of(true);
        }

        // 否则尝试刷新令牌
        return this.refreshToken();
    }

    // 刷新JWT
    refreshToken(): Observable<boolean> | void {
        const token = this.getToken();
        if (!token) return of(false);

        this.http.post(this.REFRESH_URL, {
            token: token
        }, {
            headers: new HttpHeaders({
                'Content-Type': 'application/json'
            })
        }).subscribe(
            {
                next: (response: any) => {
                    // 假设响应中包含新的token和过期时间
                    const newToken = response.data.token;
                    const newExpiry = response.data.expiration;
                    const currentUser = response.data.employee; // 假设响应中包含用户ID

                    // 存储新的token和过期时间
                    this.storeToken(newToken, newExpiry, currentUser.id);
                    return of(true);
                },
                error: (error) => {
                    console.error('Token refresh failed', error);
                    return of(false);
                }
            }
        )
    }

    // 清除JWT
    logout(): void {
        localStorage.removeItem(this.TOKEN_KEY);
        localStorage.removeItem(this.EXPIRY_KEY);
        localStorage.removeItem(this.USER_ID_KEY);
    }
}

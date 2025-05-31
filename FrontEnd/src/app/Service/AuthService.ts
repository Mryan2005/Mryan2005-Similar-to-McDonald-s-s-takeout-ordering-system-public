import { Injectable, PLATFORM_ID, Inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, catchError, throwError, of, map } from 'rxjs';
import { isPlatformBrowser } from '@angular/common';

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    private token: string | null = null;
    private refreshTokenValue: string | null = null;
    private id: number | null = null;
    private isBrowser: boolean;
    private readonly TOKEN_EXPIRY_KEY = 'auth_token_expiry';

    constructor(
        private http: HttpClient,
        @Inject(PLATFORM_ID) platformId: Object
    ) {
        this.isBrowser = isPlatformBrowser(platformId);

        // 只在浏览器环境下从localStorage读取数据
        if (this.isBrowser) {
            this.token = localStorage.getItem('token');
            this.refreshTokenValue = localStorage.getItem('refreshToken');
            this.id = localStorage.getItem('userId') ? parseInt(localStorage.getItem('userId')!, 10) : null;
        }
    }

    // 修改setToken方法，同时设置过期时间
    setToken(token: string): void {
        this.token = token;
        if (this.isBrowser) {
            localStorage.setItem('token', token);

            // 解析JWT令牌获取过期时间
            try {
                const payload = JSON.parse(atob(token.split('.')[1]));
                if (payload.exp) {
                    // 转换为毫秒时间戳并保存
                    const expiryDate = new Date(payload.exp * 1000).toISOString();
                    this.setTokenExpiry(expiryDate);
                }
            } catch (e) {
                console.error('解析令牌失败:', e);
            }
        }
    }

    setRefreshToken(refreshToken: string): void {
        this.refreshTokenValue = refreshToken;
        if (this.isBrowser) {
            localStorage.setItem('refreshToken', refreshToken);
        }
    }

    setUserId(id: number): void {
        this.id = id;
        if (this.isBrowser) {
            localStorage.setItem('userId', id.toString());
        }
    }

    getToken(): string | null {
        return this.token;
    }

    getRefreshToken(): string | null {
        return this.refreshTokenValue;
    }

    getUserId(): number | null {
        return this.id;
    }

    refreshToken(): Observable<any> {
        return this.http.post<any>('http://localhost:8080/user/refresh-token', {
            refreshToken: this.refreshTokenValue
        }).pipe(
            catchError(error => {
                this.logout();
                return throwError(() => error);
            })
        );
    }

    logout(): void {
        this.token = null;
        this.refreshTokenValue = null;

        if (this.isBrowser) {
            localStorage.removeItem('token');
            localStorage.removeItem('refreshToken');
        }
    }

    isLoggedIn(): boolean {
        return !!this.token;
    }

    // 检查是否有有效的认证令牌
    hasValidToken(): boolean {
        const token = this.getToken();
        if (!token) return false;
        console.log(token);

        const expiry = this.getTokenExpiry();
        console.log(expiry);
        if (!expiry) return false;

        return new Date(expiry) > new Date();
    }

    // 如果不存在，还需添加此辅助方法
    private getTokenExpiry(): string | null {
        return localStorage.getItem(this.TOKEN_EXPIRY_KEY);
    }

    validateToken(): Observable<boolean> {
        if (!this.getToken()) {
            return new Observable(observer => {
                observer.next(false);
                observer.complete();
            });
        }

        // 使用 HTTP 请求验证令牌
        const headers = new HttpHeaders({
            'Authorization': `Bearer ${this.getToken()}`
        });

        // 向后端发送验证请求
        return this.http.get<any>('http://localhost:8080/user/validate-token', { headers })
            .pipe(
                map(response => true),  // 如果请求成功，令牌有效
                catchError(error => {
                    console.error('令牌验证失败:', error);
                    return of(false);  // 请求失败，令牌无效
                })
            );
    }

    // 添加设置令牌过期时间的方法
    setTokenExpiry(expiry: string): void {
        if (this.isBrowser) {
            localStorage.setItem(this.TOKEN_EXPIRY_KEY, expiry);
        }
    }
}

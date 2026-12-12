import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {EMPTY, Observable, catchError, filter, finalize, map, of, shareReplay, switchMap, throwError} from 'rxjs';
import {md5} from 'js-md5';

export const ADMIN_URL = 'http://localhost:8083';
const AUTH_URL = ADMIN_URL + '/auth/employee/';
const REFRESH_WINDOW = 30 * 60 * 1000;

export interface EmployeeProfile {
    id: number;
    name: string;
    admin: boolean;
    deleted: boolean;
    language: string;
    region: string;
}

interface Session {
    employee: EmployeeProfile;
    token: string;
    expiration: number;
}

@Injectable({providedIn: 'root'})
export class JwtService {
    private pending?: {token: string, result: Observable<boolean>};
    private generation = 0;

    constructor(private http: HttpClient) {}

    storeToken(token: string, durationMs: number, uid: number) {
        localStorage.setItem('jwt_token', token);
        localStorage.setItem('jwt_token_expiry', String(Date.now() + Number(durationMs)));
        localStorage.setItem('jwt_user_id', String(uid));
    }

    getToken() { return localStorage.getItem('jwt_token'); }

    private remaining() {
        return Number(localStorage.getItem('jwt_token_expiry')) - Date.now();
    }

    isTokenValid() {
        return !!this.getToken() && this.remaining() > 0;
    }

    private save(data: Session) {
        if (!data?.token || !data.employee?.id || !Number.isFinite(Number(data.expiration)) || data.expiration <= 0) {
            throw new Error('登录响应不完整');
        }
        this.storeToken(data.token, data.expiration, data.employee.id);
        return data.employee;
    }

    login(id: number, password: string) {
        const generation = ++this.generation;
        return this.http.post<{data: Session}>(AUTH_URL + 'login', {id, password: md5(password)}).pipe(
            filter(() => this.generation === generation),
            map(({data}) => this.save(data))
        );
    }

    checkAndRefreshToken(): Observable<boolean> {
        const token = this.getToken();
        if (!token || !this.isTokenValid()) return of(false);
        if (this.remaining() > REFRESH_WINDOW) return of(true);
        if (this.pending?.token === token) return this.pending.result;

        // 同一会话并发读取资料和列表时，只续期一次。
        const result = this.http.post<{data: Session}>(AUTH_URL + 'refreshToken', {},
            {headers: {Authorization: 'Bearer ' + token}}).pipe(
            map(({data}) => {
                if (this.getToken() !== token) return false;
                this.save(data);
                return true;
            }),
            catchError(error => {
                if (error.status === 401 && this.getToken() === token) this.logout();
                return of(false);
            }),
            finalize(() => {
                if (this.pending?.token === token) this.pending = undefined;
            }),
            shareReplay({bufferSize: 1, refCount: true})
        );
        this.pending = {token, result};
        return result;
    }

    authorized<T>(send: (headers: {Authorization: string}) => Observable<T>): Observable<T> {
        const previous = this.getToken();
        return this.checkAndRefreshToken().pipe(switchMap(valid => {
            const token = this.getToken();
            if (!valid || !token) {
                if (token && token !== previous) return EMPTY;
                return throwError(() => new Error('无法验证登录，请稍后重试'));
            }
            // 登录已切换时，旧响应连同权限错误一起丢弃。
            return send({Authorization: 'Bearer ' + token}).pipe(
                filter(() => this.getToken() === token),
                catchError(error => {
                    if (this.getToken() !== token) return EMPTY;
                    if (error.status === 401) this.logout();
                    return throwError(() => error);
                })
            );
        }));
    }

    profile() {
        return this.authorized(headers => this.http.post<{data: {UserClass: EmployeeProfile}}>(
            AUTH_URL + 'validate-token', {}, {headers}
        )).pipe(map(response => response.data.UserClass));
    }

    savePreferences(language: string, region: string) {
        return this.authorized(headers => this.http.put<{data: EmployeeProfile}>(
            AUTH_URL + 'preferences', {language, region}, {headers}
        )).pipe(map(response => response.data));
    }

    logout() {
        this.generation++;
        this.pending = undefined;
        for (const key of ['jwt_token', 'jwt_token_expiry', 'jwt_user_id']) localStorage.removeItem(key);
    }
}

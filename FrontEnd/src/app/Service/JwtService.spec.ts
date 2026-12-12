import {provideHttpClient} from '@angular/common/http';
import {HttpTestingController, provideHttpClientTesting} from '@angular/common/http/testing';
import {TestBed} from '@angular/core/testing';
import {firstValueFrom} from 'rxjs';
import {JwtService} from './JwtService';

describe('员工登录续期', () => {
    let service: JwtService;
    let http: HttpTestingController;
    beforeEach(() => {
        TestBed.configureTestingModule({providers: [provideHttpClient(), provideHttpClientTesting()]});
        service = TestBed.inject(JwtService);
        http = TestBed.inject(HttpTestingController);
    });
    afterEach(() => {
        service.logout();
        http.verify();
    });

    it('将有效时长转换为到期时间，临近到期时使用员工接口刷新', async () => {
        service.storeToken('first', 60000, 12);
        expect(service.isTokenValid()).toBe(true);
        const refreshed = firstValueFrom(service.checkAndRefreshToken());
        const req = http.expectOne('http://localhost:8083/auth/employee/refreshToken');
        expect(req.request.method).toBe('POST');
        expect(req.request.headers.get('Authorization')).toBe('Bearer first');
        req.flush({data: {token: 'second', expiration: 86400000, employee: {id: 12}}});
        expect(await refreshed).toBe(true);
        expect(service.getToken()).toBe('second');
        expect(await firstValueFrom(service.checkAndRefreshToken())).toBe(true);
    });

    it('退出后忽略尚未完成的续期请求', async () => {
        service.storeToken('old', 60000, 12);
        const refreshed = firstValueFrom(service.checkAndRefreshToken());
        service.logout();
        http.expectOne('http://localhost:8083/auth/employee/refreshToken')
            .flush({data: {token: 'late', expiration: 86400000, employee: {id: 12}}});
        expect(await refreshed).toBe(false);
        expect(service.getToken()).toBeNull();
    });
});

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

    it('并发读取资料只续期一次，随后使用新的令牌', async () => {
        service.storeToken('old', 60000, 12);
        const profile = firstValueFrom(service.profile());
        const second = firstValueFrom(service.checkAndRefreshToken());
        const employee = {id: 12, name: 'Test', admin: false};
        http.expectOne('http://localhost:8083/auth/employee/refreshToken')
            .flush({data: {token: 'next', expiration: 86400000, employee}});
        const validation = http.expectOne('http://localhost:8083/auth/employee/validate-token');
        expect(validation.request.headers.get('Authorization')).toBe('Bearer next');
        validation.flush({data: {UserClass: employee}});
        expect(await second).toBe(true);
        expect((await profile).id).toBe(12);
    });

    it('切换账号后忽略上个账号的偏好响应和过期通知', () => {
        service.storeToken('first', 86400000, 7);
        let applied = false;
        service.savePreferences('zh-CN', 'CN').subscribe(() => applied = true);
        service.profile().subscribe(() => applied = true);
        service.storeToken('second', 86400000, 8);
        const update = http.expectOne('http://localhost:8083/auth/employee/preferences');
        expect(update.request.method).toBe('PUT');
        expect(update.request.body).toEqual({language: 'zh-CN', region: 'CN'});
        update.flush({data: {id: 7}});
        http.expectOne('http://localhost:8083/auth/employee/validate-token')
            .flush({}, {status: 401, statusText: 'Unauthorized'});
        expect(applied).toBe(false);
        expect(service.getToken()).toBe('second');
    });

    it('退出后迟到的登录响应不会恢复会话', () => {
        const pending = service.login(12, 'example').subscribe();
        const req = http.expectOne('http://localhost:8083/auth/employee/login');
        expect(req.request.body.id).toBe(12);
        expect(req.request.body.password).not.toBe('example');
        service.logout();
        req.flush({data: {token: 'late', expiration: 60000, employee: {id: 12}}});
        expect(pending.closed).toBe(true);
        expect(service.getToken()).toBeNull();
    });
});

/**
 * Copyright (C) 2025 Yan Zhizhong
 * This program comes with ABSOLUTELY NO WARRANTY; for details type 'show w'.
 * This is free software, and you are welcome to redistribute it under certain conditions;
 * type 'show c' for details.
 */

import {Component, DestroyRef, PLATFORM_ID, inject, signal} from '@angular/core';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {CommonModule, isPlatformBrowser} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {TranslateService} from '@ngx-translate/core';
import {Observable, finalize, interval} from 'rxjs';
import {EmployeeProfile, JwtService} from './Service/JwtService';
import {AvatarComponent} from './component/avatar/avatar.component';
import {DesktopWindow, DockbarComponent} from './component/dockbar/dockbar.component';
import {ManagementComponent} from './component/management/management.component';
import {TopbarComponent} from './component/topbar/topbar.component';
import {WindowComponent} from './component/window/window.component';

type SettingsPage = 'General' | '地区与语言' | 'wallpaper' | 'userSetting' | 'userCenter' | 'AvatarAndAvatarAccessory';

@Component({
    selector: 'app-root',
    imports: [DockbarComponent, TopbarComponent, WindowComponent, CommonModule, AvatarComponent, FormsModule, ManagementComponent],
    templateUrl: './app.component.html',
    styleUrl: './app.component.scss'
})
export class AppComponent {
    private readonly auth = inject(JwtService);
    private readonly translate = inject(TranslateService);
    private readonly destroyRef = inject(DestroyRef);
    private readonly browser = isPlatformBrowser(inject(PLATFORM_ID));
    readonly title = 'FrontEnd';
    readonly clock = signal('');
    readonly windows: DesktopWindow[] = [];
    readonly sections = ['Menu', 'Employees'] as const;
    private readonly maximized = new Set<DesktopWindow>();
    private readonly overlapping = new Set<DesktopWindow>();
    page: SettingsPage = 'General';
    username?: number;
    password = '';
    loggingIn = false;
    saving = false;
    errorMessage = '';
    employee: EmployeeProfile | null = null;
    language = 'zh-CN';
    region = 'CN';
    readonly wallpapers = [
        {name: '陆家嘴', imageUrl: '/assets/imgs/bg.jpg'},
        {name: '壁纸 2', imageUrl: '/assets/imgs/bg(1).jpg'}
    ];
    wallpaper = this.wallpapers[0];
    readonly frames = ['lofter_1745829606614.png', 'lofter_1745829609022.png', 'lofter_1745829613424.png']
        .map(file => '/assets/avatarAccessory/' + file);
    frame = '';
    avatar = '/assets/icons/User.png';

    get topWindow() { return this.windows.at(-1) || 'Desktop'; }
    get isDockDisable() { return this.overlapping.size > 0 || this.maximized.size > 0; }

    ngOnInit() {
        if (!this.browser) return;
        this.clock.set(new Date().toLocaleString());
        interval(1000).pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => this.clock.set(new Date().toLocaleString()));
        this.destroyRef.onDestroy(() => this.releaseAvatar());
        const saved = localStorage.getItem('DesktopWallpaper');
        this.wallpaper = this.wallpapers.find(item => item.imageUrl === saved) ?? this.wallpapers[0];
        this.translate.setDefaultLang('zh-CN');
        this.language = this.translate.getBrowserLang() === 'en' ? 'en-US' : 'zh-CN';
        this.translate.use(this.language);
        if (this.auth.isTokenValid()) this.loadProfile();
        else this.auth.logout();
    }

    toggleWindow(name: DesktopWindow) {
        if (this.windows.includes(name)) return this.closeWindow(name);
        if (name === 'Employees' && !this.employee?.admin) return;
        if (name === 'Menu' && !this.employee) return;
        this.windows.push(name);
    }

    closeWindow(name: DesktopWindow, reset = false) {
        const index = this.windows.indexOf(name);
        if (index >= 0) this.windows.splice(index, 1);
        this.maximized.delete(name);
        this.overlapping.delete(name);
        if (reset && name === 'Settings') {
            this.page = 'General';
            this.password = '';
            this.errorMessage = '';
        }
    }

    setOverlap(name: DesktopWindow, overlaps: boolean) {
        if (overlaps) this.overlapping.add(name);
        else this.overlapping.delete(name);
    }

    maximize(name: DesktopWindow, enabled: boolean) {
        if (enabled) this.maximized.add(name);
        else this.maximized.delete(name);
    }

    openAccount() {
        this.page = this.employee && this.auth.isTokenValid() ? 'userCenter' : 'userSetting';
        if (!this.auth.isTokenValid()) this.logout();
        else this.loadProfile();
    }

    private applyEmployee(employee: EmployeeProfile) {
        this.employee = employee;
        if (!employee.admin) this.closeWindow('Employees');
        this.language = employee.language || 'zh-CN';
        this.region = employee.region || 'CN';
        this.translate.use(this.language);
        if (this.page === 'userSetting') this.page = 'userCenter';
    }

    private loadProfile() {
        this.updateProfile(this.auth.profile(), '获取员工信息失败');
    }

    login() {
        if (this.loggingIn) return;
        const id = Number(this.username);
        if (!Number.isSafeInteger(id) || id <= 0 || !this.password) {
            this.errorMessage = '请输入工号和密码';
            return;
        }
        this.loggingIn = true;
        this.errorMessage = '';
        this.auth.login(id, this.password).pipe(
            takeUntilDestroyed(this.destroyRef), finalize(() => this.loggingIn = false)
        ).subscribe({
            next: employee => {
                this.password = '';
                this.applyEmployee(employee);
            },
            error: err => this.errorMessage = err.error?.message || '登录失败，请检查工号和密码'
        });
    }

    savePreferences() {
        this.translate.use(this.language);
        if (!this.employee || this.saving) return;
        this.saving = true;
        this.updateProfile(this.auth.savePreferences(this.language, this.region), '更新偏好失败');
    }

    private updateProfile(request: Observable<EmployeeProfile>, failure: string) {
        this.errorMessage = '';
        request.pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.saving = false)).subscribe({
            next: employee => this.applyEmployee(employee),
            error: err => {
                if (!this.auth.isTokenValid()) this.logout();
                this.errorMessage = err.error?.message || failure;
            }
        });
    }

    logout() {
        this.auth.logout();
        this.closeWindow('Menu');
        this.closeWindow('Employees');
        this.employee = null;
        this.password = '';
        this.username = undefined;
        this.errorMessage = '';
        this.frame = '';
        this.releaseAvatar();
        this.page = 'userSetting';
    }

    selectWallpaper(item: {name: string, imageUrl: string}) {
        this.wallpaper = item;
        localStorage.setItem('DesktopWallpaper', item.imageUrl);
        localStorage.setItem('DesktopWallpaperName', item.name);
    }

    previewAvatar(event: Event) {
        const file = (event.target as HTMLInputElement).files?.[0];
        if (!file || !['image/jpeg', 'image/png', 'image/gif'].includes(file.type)) return;
        this.releaseAvatar();
        this.avatar = URL.createObjectURL(file);
    }

    private releaseAvatar() {
        if (this.avatar.startsWith('blob:')) URL.revokeObjectURL(this.avatar);
        this.avatar = '/assets/icons/User.png';
    }
}

/**
 * Copyright (C) 2025 Yan Zhizhong
 * This program comes with ABSOLUTELY NO WARRANTY; for details type 'show w'.
 * This is free software, and you are welcome to redistribute it under certain conditions;
 * type 'show c' for details.
 */

import {ChangeDetectorRef, Component, ElementRef, Inject, PLATFORM_ID, ViewChild} from '@angular/core';
import {DockbarComponent} from './component/dockbar/dockbar.component';
import {TopbarComponent} from './component/topbar/topbar.component';
import {WindowComponent} from "./component/window/window.component";
import {DataService} from './Service/DataService';
import {CommonModule, isPlatformBrowser} from '@angular/common';
import {AvatarComponent} from './component/avatar/avatar.component';
import {FormsModule} from '@angular/forms';
import {JwtService} from './Service/JwtService';
import {HttpClient, HttpHeaders} from '@angular/common/http';
import {EmulationStack} from './util/EmulationStack';
import {WindowStatusService} from './Service/WindowStatusService';
import {TranslateModule, TranslateService} from '@ngx-translate/core';
import {CharacterService} from './Service/CharacterService';
import {TTSService} from './Service/TTSService';
import {AddMenuItemComponent} from './component/add-menu-item/add-menu-item.component';


import {md5} from 'js-md5';
import {finalize} from 'rxjs';

interface EmployeeProfile {
    id: number;
    name: string;
    admin: boolean;
    region: string;
    language: string;
}

@Component({
    selector: 'app-root',
    imports: [DockbarComponent, TopbarComponent, WindowComponent, CommonModule, AvatarComponent, FormsModule, TranslateModule, AddMenuItemComponent],
    templateUrl: './app.component.html',
    styleUrl: './app.component.scss',
})
export class AppComponent {

    @ViewChild('searchInput') searchInput!: ElementRef;
    @ViewChild('sourceCodeFrame') sourceCodeiFrame!: ElementRef;
    @ViewChild('additionalPhrasesList') additionalList!: ElementRef;
    @ViewChild('searchInput') searchInputElement!: ElementRef;

    currentUserSettingPage: 'Login' | 'register' | 'forgetPassword' = 'Login';
    showMenuItemManagerWindow: boolean = false;
    isDictSiderbarVisible: boolean = true;
    editor: any;
    selectedFile: File | null = null;
    currentTime: string = "";
    usersInUserManage: any[] = [];
    newUser: any = {
        username: '',
        password: '',
        confirmPassword: '',
        email: '',
        name: '',
        role: '普通用户'
    }

    updateTime(): void {
        const now = new Date();
        this.currentTime = now.toLocaleString(undefined, {
            year: 'numeric',
            month: 'numeric',
            day: 'numeric',
            hour: 'numeric',
            minute: 'numeric',
            second: 'numeric',
        });

        requestAnimationFrame(() => {
            setTimeout(() => {
                this.updateTime();
            }, 1000); // 每分钟运行一次
        });
    }

    constructor(private translate: TranslateService,
                private dataService: DataService,
                private authService: JwtService,
                private http: HttpClient,
                private cdr: ChangeDetectorRef,
                public windowsStatus: WindowStatusService,
                public characterService: CharacterService,
                public ttsService: TTSService,
                @Inject(PLATFORM_ID) private platformId: Object) {
        // 设置默认语言
        this.translate.setDefaultLang('zh-CN');

        // 检测用户的浏览器语言（可选）
        const browserLang: string = this.translate.getBrowserLang() || 'zh-CN';
        if (browserLang.match(/en|fr/)) {
            this.translate.use(browserLang);
        } else {
            this.translate.use('zh-CN');
        }
    }
    isDockDisable: boolean = false;
    username: number | undefined = undefined;
    password = '';

    currentUser: {
        id: number,
        username: string,
        email: string,
        avatar: string,
        name: string,
        qq: string,
        role: string,
        avatarAccessory: string,
        sex: string,
        level: number,
        canLogin: boolean,
        language: string,
        region: string,
        wallpaper: string,
        wallpaperPath: string,
        avatarAccessoryPath: string
    } = {
        id: -1,
        username: '未登录',
        email: '',
        avatar: 'https://example.invalid/avatar.png',
        name: '',
        qq: '',
        role: '普通用户',
        avatarAccessory: '',
        sex: '',
        level: 0,
        canLogin: true,
        language: "zh-CN",
        region: "CN",
        wallpaper: '陆家嘴',
        wallpaperPath: '',
        avatarAccessoryPath: ''
    }
    originAvatar: string = "https://example.invalid/avatar.png";
    systemInfo: any;
    overlays: {
        title: string,
        message: string,
        icon: string
    }[] = [];

    MenuItemManagerStack: EmulationStack = new EmulationStack();
    SettingsWindowStack = new EmulationStack();
    UserManageWindowStack = new EmulationStack();
    topWindow: string = 'Desktop';

    token: string = ''; // 初始为空字符串
    headers = new HttpHeaders({
        'Content-Type': 'application/json'
    });

    title = 'FrontEnd';
    showSettingWindow: boolean = false;
    showUserManageWindow: boolean = false;
    showSourceCodeWindow: boolean = false;
    selectedTag: 'userSetting' | 'Appearance' | 'Accessibility' | 'wallpaper' | 'General' | 'Language' |
        'desktopAndDock' | 'PrivacyAndSecurity' | 'controlCenter' | 'SiriAndSpotlight' | '' = 'General';

    wallpapers: any[] = [];
    AvatarAccessories: any[] = [];

    errorMessage: string = '';

    selectedTagOnUserManage: 'userManage' | 'userGroup' = 'userManage';

    loggingIn = false;


    ngOnInit() {
        if (isPlatformBrowser(this.platformId)) {
            this.updateTime();
            // 浏览器环境下执行本地存储相关代码
            if(this.currentUser.id === -1) {
                if(localStorage.getItem("DesktopWallpaper")) {
                    this.currentUser.wallpaperPath = localStorage.getItem("DesktopWallpaper") || '/assets/imgs/bg.jpg';
                    this.currentUser.wallpaper = localStorage.getItem("DesktopWallpaperName") || '陆家嘴';
                } else {
                    this.currentUser.wallpaperPath = '/assets/imgs/bg.jpg';
                    localStorage.setItem("DesktopWallpaper", this.currentUser.wallpaperPath);
                    localStorage.setItem("DesktopWallpaperName", this.currentUser.wallpaper);
                }
            }
        } else {
            // 服务器环境下使用默认值
            if(this.currentUser.id === -1) {
                this.currentUser.wallpaperPath = '/assets/imgs/bg.jpg';
                this.currentUser.wallpaper = '陆家嘴';
            }
        }
        if (!isPlatformBrowser(this.platformId)) return;
        if (this.authService.getToken()) {
            if (!this.authService.isTokenValid()) this.authService.logout();
            else this.loadUserInfo();
        }
        this.dataService.message$.subscribe(message => {
            if (message === 'setting') {
                this.topWindow = 'Settings';
                this.showSettingWindow = !this.showSettingWindow;
                this.windowsStatus.settingsAlive = this.showSettingWindow;
                if(this.SettingsWindowStack.size() === 0) {
                    this.selectedTag = 'General';
                    this.SettingsWindowStack.push('General');
                }
            } else if (message === 'userManage') {
                this.topWindow = 'UserManage';
                this.showUserManageWindow = !this.showUserManageWindow;
                this.windowsStatus.userManageAlive = this.showUserManageWindow;
                if(this.UserManageWindowStack.size() === 0) {
                    this.UserManageWindowStack.push('userManage');
                    this.loadAllUsers();
                }
            } else if (message == 'SourceCode') {
                this.topWindow = 'SourceCode';
                this.showSourceCodeWindow = !this.showSourceCodeWindow;
                this.windowsStatus.sourceCodeAlive = this.showSourceCodeWindow;
            }
        });
        if(this.currentUser.id === -1) {
            if(typeof window !== 'undefined' && window.localStorage) {
                if (localStorage.getItem("DesktopWallpaper")) {
                    this.currentUser.wallpaperPath = localStorage.getItem("DesktopWallpaper") || '/assets/imgs/bg.jpg';
                    this.currentUser.wallpaper = localStorage.getItem("DesktopWallpaperName") || '陆家嘴';
                } else {
                    this.currentUser.wallpaperPath = '/assets/imgs/bg.jpg';
                    localStorage.setItem("DesktopWallpaper", this.currentUser.wallpaperPath);
                    localStorage.setItem("DesktopWallpaperName", this.currentUser.wallpaper);
                }
            }
        } else {
            fetch("http://localhost:8083/images/" + this.currentUser.wallpaper, {
                method: "GET",
                headers: {
                    "Content-Type": "application/json"
                }
            }).then(response => response.json()).then(
                data => {
                    this.currentUser.wallpaperPath = data.imageUrl;
                }
            ).catch(error => {
                console.error("Error:", error);
                this.errorMessage = "网络异常，请稍后再试";
            });
        }

        this.SettingsWindowStack.clear();
        this.UserManageWindowStack.clear();
        this.loadAllImages();
    }

    loadAllImages() {
        this.http.get('http://localhost:8083/images', { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response) {
                        this.wallpapers = response;
                    } else {
                        console.error('获取图片失败:', response);
                    }
                },
                error: (error) => {
                    console.error('获取图片失败:', error);
                }
            });
    }

    saveWallpaperToLocal() {
        if (isPlatformBrowser(this.platformId)) {
            localStorage.setItem("DesktopWallpaper", this.currentUser.wallpaperPath);
            localStorage.setItem("DesktopWallpaperName", this.currentUser.wallpaper);
        }
    }

    private applyEmployee(employee: EmployeeProfile) {
        this.token = this.authService.getToken() || '';
        this.headers = new HttpHeaders({Authorization: 'Bearer ' + this.token});
        this.currentUser = {
            ...this.currentUser, ...employee, username: employee.name,
            role: employee.admin ? '系统管理员' : '普通员工'
        };
        if (employee.language) this.switchLanguage(employee.language);
    }

    loadUserInfo() {
        const previous = this.authService.getToken();
        this.authService.checkAndRefreshToken().subscribe(valid => {
            if (!valid) {
                if (!this.authService.isTokenValid()) this.logout();
                else if (previous === this.authService.getToken()) this.errorMessage = '暂时无法刷新登录，请稍后重试';
                return;
            }
            const token = this.authService.getToken();
            this.http.post<{data: {UserClass: EmployeeProfile}}>(
                'http://localhost:8083/auth/employee/validate-token', {}, { headers: {Authorization: 'Bearer ' + token} }
            ).subscribe({
                next: result => {
                    if (token === this.authService.getToken()) this.applyEmployee(result.data.UserClass);
                },
                error: err => {
                    if (token !== this.authService.getToken()) return;
                    if (err.status === 401) this.logout();
                    else this.errorMessage = '加载员工信息失败';
                }
            });
        });
    }

    openRegionLanguagePart() {
        this.SettingsWindowStack.push('地区与语言');
    }

    onDictWindowMaximize(e: any) {
        this.isDockDisable = e;
        this.windowsStatus.dictionaryMaximized = true;
    }

    goBack() {
        this.SettingsWindowStack.pop();
    }

    selectTag(selectedItem: string) {
        this.SettingsWindowStack.clear();
        this.selectedTag = selectedItem as '' | 'Appearance' | 'Accessibility' | 'wallpaper' | 'General' | 'Language' |
            'desktopAndDock' | 'PrivacyAndSecurity' | 'controlCenter' | 'SiriAndSpotlight' | 'userSetting';
        this.SettingsWindowStack.push(this.selectedTag);
        if(this.selectedTag === 'userSetting') {
            // 校验token的有效性
            if (!this.authService.isTokenValid()) {
                console.warn("令牌无效，跳转到登录页面");
                this.currentUserSettingPage = 'Login';
                this.SettingsWindowStack.push('userSetting');
                console.log(this.currentUserSettingPage);
            } else {
                this.SettingsWindowStack.push('userCenter');
                this.loadUserInfo();
            }
        } else if (this.selectedTag === 'wallpaper') {
            this.SettingsWindowStack.push('wallpaper');
            this.loadAllImages();
        }
    }


    selectTagOnUserManage(selectedItem: string) {
        if(selectedItem === 'userManage' || selectedItem === 'userGroup') {
            this.UserManageWindowStack.clear();
            this.selectedTagOnUserManage = selectedItem as 'userManage' | 'userGroup';
            this.UserManageWindowStack.push(this.selectedTagOnUserManage);
            console.debug(this.selectedTagOnUserManage);
            switch (this.selectedTagOnUserManage) {
                case "userManage":
                    this.loadAllUsers();
                    break;
            }
        } else {
            this.UserManageWindowStack.push(selectedItem);
            this.newUser = {
                username: '',
                password: '',
                confirmPassword: '',
                email: '',
                name: '',
                role: '普通用户'
            }
        }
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
        this.http.post<{data: {token: string, expiration: number, employee: EmployeeProfile}}>(
            'http://localhost:8083/auth/employee/login', {id, password: md5(this.password)}
        ).pipe(finalize(() => this.loggingIn = false)).subscribe({
            next: ({data}) => {
                if (!data?.token || !data.employee || !(data.expiration > 0)) {
                    this.errorMessage = '登录响应不完整';
                    return;
                }
                this.password = '';
                this.authService.storeToken(data.token, data.expiration, data.employee.id);
                this.applyEmployee(data.employee);
                this.SettingsWindowStack.pop();
                this.SettingsWindowStack.push('userCenter');
            },
            error: err => this.errorMessage = err.error?.message || '登录失败，请检查工号和密码'
        });
    }

    onWindowClose(windowName: string) {
        switch (windowName) {
            case 'Setting':
            case 'Settings':
                this.showSettingWindow = false;
                this.windowsStatus.settingsAlive = this.showSettingWindow;
                this.SettingsWindowStack.clear();
                this.selectedTag = 'General';
                this.topWindow = 'Desktop';
                if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
                    this.isDockDisable = false;
                }
                break;
            case 'UserManage':
                this.showUserManageWindow = false;
                this.UserManageWindowStack.clear();
                this.windowsStatus.userManageAlive = this.showUserManageWindow;
                this.selectedTagOnUserManage = 'userManage';
                this.topWindow = 'Desktop';
                if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
                    this.isDockDisable = false;
                }
                break;
            case 'SourceCode':
                this.showSourceCodeWindow = false;
                this.windowsStatus.sourceCodeAlive = this.showSourceCodeWindow;
                this.windowsStatus.sourceCodeMaximized = false;
                this.topWindow = 'Desktop';
                if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
                    this.isDockDisable = false;
                }
                break;
        }
    }

    onWindowMinimize(windowName: string) {
        switch (windowName) {
            case 'UserManage':
                this.showUserManageWindow = false;
                this.topWindow = 'Desktop';
                this.windowsStatus.userManageAlive = this.showUserManageWindow;
                if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
                    this.isDockDisable = false;
                }
                break;
            case 'Setting':
            case 'Settings':
                this.showSettingWindow = false;
                this.topWindow = 'Desktop';
                this.windowsStatus.settingsAlive = this.showSettingWindow;
                if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
                    this.isDockDisable = false;
                }
                break;
            case 'SourceCode':
                this.showSourceCodeWindow = false;
                this.windowsStatus.sourceCodeAlive = this.showSourceCodeWindow;
                this.topWindow = 'Desktop';
                if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
                    this.isDockDisable = false;
                }
                break;
        }
    }

    onLanguageChange($event: Event) {
        this.currentUser.language = ($event.target as HTMLSelectElement).value;
        if(this.currentUser.username === '未登录') {
            return;
        }
        this.switchLanguage(this.currentUser.language);
        this.editUserInfo();
    }

    onRegionChange($event: Event) {
        this.currentUser.region = ($event.target as HTMLSelectElement).value;
        if(this.currentUser.username === '未登录') {
            return;
        }
        this.editUserInfo();
    }

    logout() {
        this.authService.logout();
        this.currentUser = {
            id: -1,
            username: '未登录',
            email: '',
            avatar: 'https://example.invalid/avatar.png',
            name: '',
            qq: '',
            role: '',
            avatarAccessory: '',
            sex: '',
            level: 0,
            canLogin: true,
            language: "zh-CN",
            region: "CN",
            wallpaper: '唐朝长安',
            wallpaperPath: '',
            avatarAccessoryPath: ''
        };
        this.originAvatar = "https://example.invalid/avatar.png";
        this.SettingsWindowStack.clear();
        this.currentUserSettingPage = 'Login';
        this.SettingsWindowStack.push('userSetting');
        this.token = '';
        this.headers = new HttpHeaders();
        this.password = '';
        this.errorMessage = '';
        this.currentUser.wallpaperPath = localStorage.getItem('DesktopWallpaper') || '/assets/imgs/bg.jpg';
    }

    editUserInfo() {
        const { language, region } = this.currentUser;
        const token = this.token;
        this.http.put<{data: EmployeeProfile}>('http://localhost:8083/auth/employee/preferences',
            { language, region }, {headers: this.headers}
        ).subscribe({
            next: result => {
                if (this.authService.getToken() === token) this.applyEmployee(result.data);
            },
            error: err => {
                if (this.authService.getToken() !== token) return;
                if (err.status === 401) this.logout();
                else alert('更新偏好失败，请稍后重试');
            }
        });
    }

    setWallpaper(wallpaper: any) {
        this.currentUser.wallpaper = wallpaper.name;
        this.currentUser.wallpaperPath = wallpaper.imageUrl;
        this.saveWallpaperToLocal();
    }

    selectWallpaper(wallpaper: any) {
        this.setWallpaper(wallpaper);
    }

    getSystemInfo() {
        this.http.get('http://localhost:8083/api/system-info', { headers: this.headers })
            .subscribe({
                next: (data) => {
                    this.systemInfo = data;
                    console.debug('System info:', this.systemInfo);
                },
                error: (error) => {
                    console.error('获取系统信息失败', error);
                    alert("获取系统信息失败");
                }
            });
    }

    onDockVisibilityChange(isVisible: boolean) {
        if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
            this.isDockDisable = isVisible;
        }
    }

    switchLanguage(lang: string) {
        this.translate.use(lang);
    }

    refreshSourceCodeiFrame() {
        const iframe = this.sourceCodeiFrame.nativeElement as HTMLIFrameElement;
        let tmp = iframe.src;
        iframe.src = "";
        iframe.src = tmp;
        console.debug('iframe 已尝试刷新');
    }

    GoToAvatarPart() {
        this.SettingsWindowStack.push("AvatarAndAvatarAccessory");
        this.loadAvatarAccessory();
        console.debug(this.SettingsWindowStack);
    }

    onFileSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        if (input.files && input.files.length > 0) {
            this.selectedFile = input.files[0];
        }
    }

    onUpload(): void {
        if (this.selectedFile) {
            const formData = new FormData();
            formData.append('file', this.selectedFile);

            this.http.post('http://localhost:8083/file/avatar/upload', formData, { responseType: 'text' }).subscribe({
                next: (response: string) => {
                    console.debug('上传成功:', response);
                    this.loadUserInfo();
                },
                error: (error) => console.error('上传失败:', error),
            });
        }
    }

    selectAvatarAccessory(AvatarAccessory: any) {
        this.currentUser.avatarAccessory = AvatarAccessory.avatarAccessoryName;
        this.editUserInfo();
    }

    loadAvatarAccessory() {
        this.http.get('http://localhost:8083/AvatarAccessory/getAll', { headers: this.headers })
            .subscribe(
                {
                    next: (response: any) => {
                        if (response.code === 200) {
                            this.AvatarAccessories = response.data;
                            console.debug('头像配件列表:', this.AvatarAccessories);
                        } else {
                            console.error('获取头像配件列表失败:', response.message);
                        }
                    },
                    error: (error) => {
                        console.error('获取头像配件列表失败:', error);
                    }
                }
            )
    }

    loadAllUsers() {
        this.http.get('http://localhost:8083/api/employees', { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response.code === 200) {
                        this.usersInUserManage = response.data;
                        console.debug('所有用户列表:', this.usersInUserManage);
                    } else {
                        console.error('获取所有用户列表失败:', response.message);
                    }
                },
                error: (error) => {
                    console.error('获取所有用户列表失败:', error);
                }
            });
    }

    editUser(user: any) {
        const newUser = { ...user };
        const newUsename = window.prompt('请输入新的用户名：', user.name);
        if (newUsename !== null) {
            newUser.username = newUsename;
            this.http.put(`http://localhost:8083/api/employees/update`, newUser, { headers: this.headers })
                .subscribe({
                    next: (response: any) => {
                        if (response.code === 200) {
                            this.loadAllUsers();
                        } else {
                            alert(response.message || "编辑用户失败");
                        }
                    },
                    error: (error) => {
                        console.error('编辑用户失败:', error);
                        alert("网络异常，编辑失败");
                    }
                });
        }
    }

    deleteUser(id: number) {
        if (!window.confirm('确定要删除该用户吗？')) {
            return;
        }
        this.http.delete(`http://localhost:8083/api/employees/${id}`, { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response.code === 200) {
                        this.loadAllUsers();
                    } else {
                        this.errorMessage = response.message || "删除用户失败";
                    }
                },
                error: (error) => {
                    console.error('删除用户失败:', error);
                    this.errorMessage = "网络异常，删除失败";
                }
            });
    }
    addUser() {
        if (this.newUser.password.length < 6 || this.newUser.password.length > 16) {
            alert("密码长度必须在6到16个字符之间");
            return;
        } else if(this.newUser.password !== this.newUser.confirmPassword) {
            alert("两次输入的密码不一致");
            return;
        }
        this.http.post('http://localhost:8083/user/register',
            {username: this.newUser.username, password: this.newUser.password, role: this.newUser.role, email: this.newUser.email,
                name: this.newUser.name
            }, { observe: 'response' })
            .subscribe({
                next: (response) => {
                    console.debug('注册成功', response);
                    if (response.status === 200 && response.body) {
                        const responseBody = response.body as any;
                        if (responseBody.code === 200) {
                            this.currentUserSettingPage = 'Login';
                            return ;
                        } else {
                            alert(responseBody.data || "注册失败");
                        }
                    } else {
                        alert("注册失败，服务器返回错误");
                    }
                },
                error: (error) => {
                    console.error("注册失败:", error);
                    if (error.error instanceof Error) {
                        alert(`客户端错误: ${error.error.message}`);
                    } else {
                        try {
                            const errorObj = error.error;
                            alert(errorObj.message || "服务器错误");
                        } catch (e) {
                            alert("无法解析错误信息");
                        }
                    }
                }
            });
    }

    selectTagOnMenuItemManagerStack(overview: string) {

    }
}

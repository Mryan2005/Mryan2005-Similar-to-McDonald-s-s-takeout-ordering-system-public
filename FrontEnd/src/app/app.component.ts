/**
 * Copyright (C) 2025 Yan Zhizhong
 * This program comes with ABSOLUTELY NO WARRANTY; for details type 'show w'.
 * This is free software, and you are welcome to redistribute it under certain conditions;
 * type 'show c' for details.
 */

import {ChangeDetectorRef, Component, ElementRef, Inject, PLATFORM_ID, ViewChild} from '@angular/core';
import {provideEchartsCore} from 'ngx-echarts';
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
import {QuillModule} from 'ngx-quill';
import {TranslateModule, TranslateService} from '@ngx-translate/core';
import * as echarts from 'echarts/core';
import {BarChart} from 'echarts/charts';
import {GridComponent} from 'echarts/components';
import {CanvasRenderer} from 'echarts/renderers';
import {CharacterService} from './Service/CharacterService';
import {provideCharts, withDefaultRegisterables} from 'ng2-charts';
import {TTSService} from './Service/TTSService';
import {AddMenuItemComponent} from './component/add-menu-item/add-menu-item.component';

echarts.use([BarChart, GridComponent, CanvasRenderer]);

@Component({
    selector: 'app-root',
    imports: [DockbarComponent, TopbarComponent, WindowComponent, CommonModule, AvatarComponent, FormsModule, QuillModule, TranslateModule, AddMenuItemComponent],
    templateUrl: './app.component.html',
    styleUrl: './app.component.scss',
    providers: [
        provideEchartsCore({ echarts }),
        provideCharts(withDefaultRegisterables())
    ]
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
    quill: any;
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

    passwordConfirm: any;


    ngOnInit() {
        this.updateTime();
        if (isPlatformBrowser(this.platformId)) {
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
        // 在组件初始化时设置token和headers
        this.token = this.authService.getToken() || '';
        this.headers = new HttpHeaders({
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${this.token}`
        });
        // 检查令牌是否存在并有效
        if (this.authService.isTokenValid()) {
            // 如果有有效令牌，获取用户信息
            console.debug("令牌有效，加载用户信息");
            this.loadUserInfo();
        } else if (this.authService.getToken()) {
            // 如果有刷新令牌，尝试刷新
            this.authService.checkAndRefreshToken()?.subscribe({
                next: () => this.loadUserInfo(),
                error: (err) => {
                    console.error('刷新令牌失败:', err);
                }
            });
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

    loadUserInfo() {
        const token = this.authService.getToken();
        const userid = this.authService.getUserId();
        let tmpWallpaperPath = this.currentUser.wallpaperPath;
        if (this.authService.isTokenValid()) {
            this.token = this.authService.getToken() || '';
            const headers = new HttpHeaders({
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${this.token}`
            });
            this.http.get(`http://localhost:8083/api/employees/${userid}`, { headers: headers })
                .subscribe({
                    next: (response: any) => {
                        if (response.id) {
                            this.currentUser = response;
                        } else if (response.code === 200) {
                            this.currentUser = response.data;
                            this.switchLanguage(this.currentUser.language);
                            if (!this.currentUser.avatar.startsWith("https://") && !this.currentUser.avatar.startsWith("http://")) {
                                this.originAvatar = "http://localhost:8083/file/avatar/load/" + this.currentUser.avatar;
                            } else {
                                this.originAvatar = this.currentUser.avatar;
                            }
                        }
                        this.currentUser.wallpaperPath = tmpWallpaperPath;
                        this.getWallpaper();
                    },
                    error: (error) => {
                        console.error('获取用户信息失败', error);
                        this.originAvatar = "https://example.invalid/avatar.png";
                        this.fetchWallpaperImage();
                        this.logout();
                    }
                });
        } else {
        }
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

    forgetPassword() {
        this.currentUserSettingPage = 'forgetPassword';
        this.errorMessage = "";
    }

    register() {
        this.currentUserSettingPage = 'register';
        this.errorMessage = "";
    }

    turnToLogin() {
        this.currentUserSettingPage = 'Login';
        this.errorMessage = "";
    }

    // 在登录页面或应用初始化时添加
    clearInvalidTokens() {
        const token = localStorage.getItem('token');
        if (token) {
            try {
                // 检查令牌是否有效
                this.authService.checkToken()?.subscribe(
                    (valid: boolean) => {
                        if (!valid) {
                            console.warn('检测到无效令牌，正在清除...');
                            this.authService.logout();
                        }
                    },
                    (error: any) => {
                        console.error('令牌验证出错，正在清除所有凭证', error);
                        this.authService.logout();
                    }
                );
            } catch (e) {
                this.authService.logout();
            }
        }
    }

    login1() {
        console.info("尝试登录用户:", this.username);
        this.clearInvalidTokens();
        this.http.post('http://localhost:8083/auth/employee/login',
            {id: this.username, password: this.password}, { observe: 'response' })
            .subscribe({
            next: (response: any) => {
                console.info('登录成功', response);
                const responseBody = response.body as any;
                if (responseBody.code === 200) {
                    // 从响应数据中获取用户信息和令牌
                    this.currentUser = responseBody.data.employee;

                    // 保存JWT令牌和刷新令牌
                    this.authService.storeToken(responseBody.data.token, responseBody.data.expiration, this.currentUser.id);

                    this.token = this.authService.getToken() || '';
                    this.headers = new HttpHeaders({
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${this.token}`
                    });

                    this.errorMessage = "登录成功";
                    // 获取壁纸
                    this.getWallpaper();
                    this.SettingsWindowStack.pop();
                    this.SettingsWindowStack.push('userCenter');
                } else {
                    this.errorMessage = response.message || "未知错误";
                }
            },
            error: (error: any) => {
                console.error('登录失败', error);
                this.errorMessage = error.message || "服务器错误";
            }
        });
    }

    register1() {
        this.http.post('http://localhost:8083/user/register',
            {username: this.username, password: this.password}, { observe: 'response' })
            .subscribe({
                next: (response) => {
                    console.info('注册成功', response);
                    if (response.status === 200 && response.body) {
                        const responseBody = response.body as any;
                        if (responseBody.code === 200) {
                            this.errorMessage = "注册成功";
                            this.currentUserSettingPage = 'Login';
                            return ;
                        } else {
                            this.errorMessage = responseBody.message || "注册失败";
                        }
                    } else {
                        this.errorMessage = "注册失败，服务器返回错误";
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

    getWallpaper(retryCount: number = 0) {
        console.info('获取用户壁纸，用户ID:', this.currentUser.id);

        // 设置最大重试次数，避免无限递归
        const MAX_RETRIES = 1;
        if (retryCount > MAX_RETRIES) {
            console.error('获取壁纸重试次数过多，可能存在令牌问题');
            this.errorMessage = "认证失败，请重新登录";
            this.logout();
            return;
        }

        // 确保令牌有效
        if (!this.authService.isTokenValid()) {
            // 尝试刷新令牌
            this.authService.checkAndRefreshToken()?.subscribe({
                next: () => this.getWallpaper(retryCount + 1), // 增加重试计数
                error: (err) => {
                    console.error('刷新令牌失败:', err);
                    this.errorMessage = "会话已过期，请重新登录";
                    this.logout();
                }
            });
            return;
        }

        this.token = this.authService.getToken() || '';
        const headers = new HttpHeaders({
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${this.token}`
        });

        // 使用路径参数而非查询参数
        this.http.get(`http://localhost:8083/api/employees/${this.currentUser.id}`, { headers: headers })
            .subscribe({
                next: (response: any) => {
                    if (response && response.data) {
                        this.currentUser = response.data;
                        if (this.currentUser && this.currentUser.wallpaper) {
                            this.fetchWallpaperImage();
                        }
                    } else {
                        console.warn('获取用户数据格式异常:', response);
                    }
                },
                error: (error) => {
                    console.error('获取用户壁纸失败:', error);
                    if (error.status === 401) {
                        this.errorMessage = "认证失败，请重新登录";
                        this.logout();
                    }
                }
            });
    }

    fetchWallpaperImage() {
        console.info('正在获取壁纸:', this.currentUser.wallpaper);
        this.token = this.authService.getToken() || '';
        const headers = new HttpHeaders({
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${this.token}`
        });
         this.http.get(`http://localhost:8083/images/${this.currentUser.wallpaper}`, { headers: headers })
            .subscribe({
                next: (response: any) => {
                    if (response && response.imageUrl) {
                        console.info(this.currentUser.wallpaperPath, response.imageUrl);
                        setTimeout(() => {
                            if(this.currentUser.wallpaperPath !== response.imageUrl) {
                                this.currentUser.wallpaperPath = response.imageUrl;
                                this.saveWallpaperToLocal();
                            }
                        }, 0);
                    } else {
                        console.warn('服务器响应缺少imageUrl字段');
                        // 使用本地资源作为默认壁纸
                        this.currentUser.wallpaperPath = '/assets/imgs/bg.jpg';
                        console.info('已切换至默认壁纸');
                    }
                },
                error: (error) => {
                    console.error("获取壁纸失败:", error);

                    // 处理403错误，尝试获取默认壁纸
                    if (error.status === 403 && this.currentUser.wallpaper !== '陆家嘴') {
                        console.warn('尝试使用默认壁纸');
                        this.currentUser.wallpaper = '陆家嘴';
                        // 使用本地资源作为默认壁纸
                        this.currentUser.wallpaperPath = '/assets/imgs/bg.jpg';
                        console.debug('已切换至默认壁纸');
                    } else {
                        console.error(`获取壁纸失败：${error.status}`);
                        // 使用本地资源作为默认壁纸
                        this.currentUser.wallpaperPath = '/assets/imgs/bg.jpg';
                        console.debug('已切换至默认壁纸');
                    }
                }
            });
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
        this.fetchWallpaperImage();
    }

    editUserInfo() {
        this.http.put("http://localhost:8083/api/employees/update",
            this.currentUser,
            {headers: this.headers}
        ).subscribe({
            next: (data: any) => {
                if (data.code === 200) {
                    this.currentUser = data.data;
                    this.loadUserInfo();
                } else {
                    alert("更新用户信息失败: " + data.message);
                }
            },
            error: (error) => {
                console.error("Error:", error);
                alert("更新用户信息失败: " + error.message);
            }
        });
    }

    setWallpaper(wallpaper: any) {
        console.debug("设置壁纸:", wallpaper);
        this.currentUser.wallpaper = wallpaper.name;
        if(this.currentUser.id === -1) {
            this.currentUser.wallpaperPath = wallpaper.imageUrl;
            this.saveWallpaperToLocal();
        } else {
            this.editUserInfo();
        }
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

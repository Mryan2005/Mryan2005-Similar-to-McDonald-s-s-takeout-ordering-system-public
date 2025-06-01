import {Component, ElementRef, Inject, PLATFORM_ID, ViewChild} from '@angular/core';
import {DockbarComponent} from './component/dockbar/dockbar.component';
import {TopbarComponent} from './component/topbar/topbar.component';
import {WindowComponent} from "./component/window/window.component";
import {DataService} from './Service/DataService';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import {AvatarComponent} from './component/avatar/avatar.component';
import { FormsModule } from '@angular/forms';
import {AuthService} from './Service/AuthService';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import {EmulationStack} from './util/EmulationStack';
import {WindowStatusService} from './Service/WindowStatusService';
import { QuillModule } from 'ngx-quill';
import Quill from 'quill';
import {TranslateModule, TranslateService } from '@ngx-translate/core';

@Component({
    selector: 'app-root',
    imports: [DockbarComponent, TopbarComponent, WindowComponent, CommonModule, AvatarComponent, FormsModule,
        QuillModule, TranslateModule],
    templateUrl: './app.component.html',
    styleUrl: './app.component.scss'
})
export class AppComponent {

    @ViewChild('searchInput') searchInput!: ElementRef;
    currentUserSettingPage: 'Login' | 'register' | 'forgetPassword' = 'Login';
    isDictSiderbarVisible: boolean = true;
    editor: any;
    quill: any;
    viewer: any;
    constructor(private translate: TranslateService,
                private dataService: DataService,
                private authService: AuthService,
                private http: HttpClient,
                public windowsStatus: WindowStatusService,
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
    quillConfig = {
        toolbar: [
            ['bold', 'italic', 'underline', 'strike'], // toggled buttons
            ['blockquote', 'code-block'],
            [{ 'header': 1 }, { 'header': 2 }, { 'header': 3 }], // custom button values
            [{ 'header': [1, 2, 3, 4, 5, 6, false] }],
            [{ 'list': 'ordered'}, { 'list': 'bullet' }],
            [{ 'script': 'sub'}, { 'script': 'super' }], // superscript/subscript
            [{ 'indent': '-1'}, { 'indent': '+1' }], // outdent/indent
            [{ 'size': ['small', false, 'large', 'huge'] }], // custom dropdown
            [{ 'color': [] }, { 'background': [] }], // dropdown with defaults from theme
            [{ 'font': [] }],
            [{ 'align': [] }],
            ['clean'], // remove formatting button
            ['link', 'image', 'video'] // link and image, video
        ],
        keyboard: {
            bindings: {
                handleEnter: {
                    key: 13,
                    handler: (range: any, context: any) => {
                        const quill = this.quill;
                        const currentFormat = quill.getFormat(range.index);
                        quill.insertText(range.index, '\n', currentFormat);
                        quill.setSelection(range.index + 1);
                        return false;
                    }
                }
            }
        },
        cursors: true
    };
    quillConfigBubble: any;
    isDockDisable: boolean = false;
    username = '';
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
        wallpaperPath: string
    } = {
        id: -1,
        username: '未登录',
        email: '',
        avatar: 'https://example.invalid/avatar.png',
        name: '',
        qq: '',
        role: '普通用户',
        avatarAccessory: 'https://example.invalid/avatar.png',
        sex: '',
        level: 0,
        canLogin: true,
        language: "zh-CN",
        region: "CN",
        wallpaper: '陆家嘴',
        wallpaperPath: ''
    }
    systemInfo: any;

    // create a stack
    DictWindowStack = new EmulationStack();
    DictWindowStackTmp = new EmulationStack();
    SettingsWindowStack = new EmulationStack();
    UserManageWindowStack = new EmulationStack();
    HaveSearched: boolean = false;
    topWindow: string = 'Desktop';

    token: string = ''; // 初始为空字符串
    headers = new HttpHeaders({
        'Content-Type': 'application/json'
    });
    isNotSearchResult: boolean = false;
    searchText: any;
    currentSearchText: string = '';
    // 普通检索，偏旁，字音
    selectedTagOnDict: 'CommonSearch' | 'Radical' | 'Pinyin' | 'she' | 'class' | 'tone' | 'rhyme' | 'deng' | 'hoo' | 'acoustical' = 'CommonSearch';
    title = 'FrontEnd';
    showBrowserWindow: boolean = false;
    showSettingWindow: boolean = false;
    selectedTag: 'userSetting' | 'Appearance' | 'Accessibility' | 'wallpaper' | 'General' | 'Language' |
        'desktopAndDock' | 'PrivacyAndSecurity' | 'controlCenter' | 'SiriAndSpotlight' | '' = 'General';
    wallpapers: any[] = [
        {imageUrl: 'https://example.invalid/avatar.png', name: '唐朝长安'},
        {imageUrl: 'https://example.invalid/avatar.png', name: '温迪'},
        {imageUrl: '/assets/imgs/bg.jpg', name: '陆家嘴'}
    ]
    errorMessage: string = '';
    showDictWindow: boolean = false;
    selectedTagOnUserManage: 'userManage' | 'userGroup' = 'userManage';
    WordNeedSearch: string = '';
    SelectedWord: any = '';
    selectedLiterature: any = '';
    passwordConfirm: any;
    searchHistory: any[] = [];
    showUserManageWindow: boolean = false;
    searchResults: any[] = [];
    newCharacters: any[] = [];
    newExampleSentences: any[] = [];
    isDictMaximized: boolean = false;
    exampleSentencesOfSelectedWord: any;
    phrasesOfSelectedWord: any;
    LiteraturesOfSelectChar: any;

    ngOnInit() {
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
        if (this.authService.hasValidToken()) {
            // 如果有有效令牌，获取用户信息
            console.log("令牌有效，加载用户信息");
            this.loadUserInfo();
        } else if (this.authService.getRefreshToken()) {
            // 如果有刷新令牌，尝试刷新
            this.authService.refreshToken().subscribe({
                next: () => this.loadUserInfo(),
                error: (err) => {
                    console.error('刷新令牌失败:', err);
                }
            });
        }
        this.dataService.message$.subscribe(message => {
            if (message === 'dictionary') {
                this.topWindow = 'Dictionary';
                this.showDictWindow = !this.showDictWindow;
                this.windowsStatus.dictionaryAlive = this.showDictWindow;
                this.loadSearchHistory();
                this.loadNewCharacters();
                this.loadNewExampleSentences();
                if(this.DictWindowStack.size() === 0) {
                    this.DictWindowStack.push('CommonSearch')
                }
            } else if (message === 'setting') {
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
                    this.loadUsers();
                }
            }
        });
        if(this.currentUser.id === -1) {
            if(localStorage.getItem("DesktopWallpaper")) {
                this.currentUser.wallpaperPath = localStorage.getItem("DesktopWallpaper") || '/assets/imgs/bg.jpg';
                this.currentUser.wallpaper = localStorage.getItem("DesktopWallpaperName") || '陆家嘴';
            } else {
                this.currentUser.wallpaperPath = '/assets/imgs/bg.jpg';
                localStorage.setItem("DesktopWallpaper", this.currentUser.wallpaperPath);
                localStorage.setItem("DesktopWallpaperName", this.currentUser.wallpaper);
            }
        } else {
            fetch("http://localhost:8080/images/" + this.currentUser.wallpaper, {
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
        this.DictWindowStack.clear();
        this.UserManageWindowStack.clear();
        this.loadAllImages();
    }

    loadAllImages() {
        this.http.get('http://localhost:8080/images', { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response && response.imageUrl) {
                        this.wallpapers = response.data;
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

    onSettingWindowClose() {
        this.showSettingWindow = false;
        this.windowsStatus.settingsAlive = this.showSettingWindow;
        this.SettingsWindowStack.clear();
        this.selectedTag = 'General';
        this.topWindow = 'Desktop';
        if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
            this.isDockDisable = false;
        }
    }

    loadNewCharacters() {
        this.http.get('http://localhost:8080/character/NewCharacter', { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response) {
                        this.newCharacters = response.data;
                        console.log(this.newCharacters);
                    } else {
                        console.error('获取新词失败:', response);
                    }
                },
                error: (error) => {
                    console.error('获取新词失败:', error);
                }
            });
    }

    loadNewExampleSentences() {
        this.http.get('http://localhost:8080/ExampleSentence/NewExampleSentence', { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response) {
                        this.newExampleSentences = response.data;
                        console.log(this.newExampleSentences);
                    } else {
                        console.error('获取新句子失败:', response);
                    }
                },
                error: (error) => {
                    console.error('获取新句子失败:', error);
                }
            });
    }

    loadUserInfo() {
        const token = this.authService.getToken();
        const userid = this.authService.getUserId();

        if (this.authService.hasValidToken()) {
            this.http.get(`http://localhost:8080/user/${userid}`, { headers: this.headers })
                .subscribe({
                    next: (response: any) => {
                        if (response.id) {
                            this.currentUser = response;
                        } else if (response.code === 200) {
                            this.currentUser = response.data;
                        }
                        this.getWallpaper();
                    },
                    error: (error) => {
                        console.error('获取用户信息失败', error);
                        this.fetchWallpaperImage();
                        this.logout();
                    }
                });
        } else {
        }
    }

    onBrowserWindowClose() {
        this.showBrowserWindow = false;
        if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
            this.isDockDisable = false;
        }
    }

    onSettingWindowMinimize() {
        this.showSettingWindow = false;
        this.topWindow = 'Desktop';
        this.windowsStatus.settingsAlive = this.showSettingWindow;
        if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
            this.isDockDisable = false;
        }
    }

    onBrowserWindowMinimize() {
        this.showBrowserWindow = false;
        if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
            this.isDockDisable = false;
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
            if (!this.authService.hasValidToken()) {
                console.log("令牌无效，跳转到登录页面");
                this.currentUserSettingPage = 'Login';
                this.SettingsWindowStack.push('userSetting');
                console.log(this.currentUserSettingPage);
            } else {
                this.SettingsWindowStack.push('userCenter');
                this.loadUserInfo();
            }
        }
    }

    selectTagOnDict(selectedItem: string) {
        this.DictWindowStack.clear();
        this.selectedTagOnDict = selectedItem as 'CommonSearch' | 'Radical' | 'Pinyin' | 'she' | 'class' | 'tone' | 'rhyme' | 'deng' | 'hoo' | 'acoustical';
        this.DictWindowStack.push(this.selectedTagOnDict);
        this.HaveSearched = false;
    }

    selectTagOnUserManage(selectedItem: string) {
        this.UserManageWindowStack.clear();
        this.selectedTagOnUserManage = selectedItem as 'userManage' | 'userGroup';
        this.UserManageWindowStack.push(this.selectedTagOnUserManage);
        console.log(this.selectedTagOnUserManage);
    }

    login() {

    }

    onDictWindowClose() {
        this.DictWindowStack.clear();
        this.showDictWindow = false;
        this.windowsStatus.dictionaryAlive = this.showDictWindow;
        this.topWindow = 'Desktop';
        this.HaveSearched = false;
        this.searchText = '';
        this.isDictSiderbarVisible = true;
        if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
            this.isDockDisable = false;
        }
    }

    onDictWindowMinimize() {
        this.showDictWindow = false;
        this.windowsStatus.dictionaryAlive = this.showDictWindow;
        if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
            this.isDockDisable = false;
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
                this.authService.validateToken().subscribe(
                    (valid: boolean) => {
                        if (!valid) {
                            console.log('检测到无效令牌，正在清除...');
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

    loadUsers() {
        this.http.get('http://localhost:8080/user', { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response.code === 200) {
                        console.log('用户列表:', response.data);
                    } else {
                        console.error('获取用户列表失败:', response.message);
                    }
                },
                error: (error) => {
                    console.error('获取用户列表失败:', error);
                }
            });
    }

    login1() {
        console.log("尝试登录用户:", this.username);
        this.clearInvalidTokens();
        this.http.post('http://localhost:8080/user/login',
            {username: this.username, password: this.password}, { observe: 'response' })
            .subscribe({
                next: (response) => {
                    console.log('登录成功', response);
                    if (response.status === 200 && response.body) {
                        const responseBody = response.body as any;

                        if (responseBody.code === 200) {
                            // 从响应数据中获取用户信息和令牌
                            this.currentUser = responseBody.data.user;

                            // 保存JWT令牌和刷新令牌
                            if (responseBody.data.token) {
                                this.authService.setToken(responseBody.data.token);
                            }

                            if (responseBody.data.refreshToken) {
                                this.authService.setRefreshToken(responseBody.data.refreshToken);
                            }

                            if (responseBody.data.user.id) {
                                this.authService.setUserId(responseBody.data.user.id);
                            }

                            this.errorMessage = "登录成功";
                            // 获取壁纸
                            this.getWallpaper();
                            this.SettingsWindowStack.pop();
                            this.SettingsWindowStack.push('userCenter');
                        } else {
                            this.errorMessage = responseBody.message || "未知错误";
                        }
                    } else {
                        this.errorMessage = "登录失败，服务器返回错误";
                    }
                },
                error: (error) => {
                    console.error('登录失败', error);
                    if (error.error instanceof Error) {
                        this.errorMessage = `客户端错误: ${error.error.message}`;
                    } else {
                        try {
                            const errorObj = error.error;
                            this.errorMessage = errorObj.message || "服务器错误";
                        } catch (e) {
                            this.errorMessage = "无法解析错误信息";
                        }
                    }
                }
            });
    }

    register1() {
        this.http.post('http://localhost:8080/user/register',
            {username: this.username, password: this.password}, { observe: 'response' })
            .subscribe({
                next: (response) => {
                    console.log('注册成功', response);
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
                        this.errorMessage = `客户端错误: ${error.error.message}`;
                    } else {
                        try {
                            const errorObj = error.error;
                            this.errorMessage = errorObj.message || "服务器错误";
                        } catch (e) {
                            this.errorMessage = "无法解析错误信息";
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
        // 使用Angular HttpClient替代fetch
        this.http.put("http://localhost:8080/editUser",
            this.currentUser,
            { headers: this.headers }
        ).subscribe({
            next: (data: any) => {
                if(data.code === 200) {
                    this.currentUser = data.data;
                    this.loadUserInfo();
                    alert("修改成功");
                } else {
                    this.errorMessage = data.data;
                }
            },
            error: (error) => {
                console.error("Error:", error);
                this.errorMessage = "网络异常，请稍后再试";
            }
        });
    }

    onRegionChange($event: Event) {
        this.currentUser.region = ($event.target as HTMLSelectElement).value;
        if(this.currentUser.username === '未登录') {
            return;
        }

        // 使用 HttpClient 替代 fetch
        this.http.put("http://localhost:8080/editUser",
            this.currentUser,
            { headers: this.headers }
        ).subscribe({
            next: (data: any) => {
                if(data.code === 200) {
                    this.currentUser = data.data;
                    this.loadUserInfo();
                    alert("修改成功");
                } else {
                    this.errorMessage = data.data;
                }
            },
            error: (error) => {
                console.error("Error:", error);
                this.errorMessage = "网络异常，请稍后再试";
            }
        });
    }

    getWallpaper() {
        console.log('获取用户壁纸，用户ID:', this.currentUser.id);

        this.http.get(`http://localhost:8080/user/${this.currentUser.id}`, { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    this.currentUser = response.data;

                    if (this.currentUser && this.currentUser.wallpaper) {
                        this.fetchWallpaperImage();
                    }
                },
                error: (error) => {
                    // 错误处理保持不变
                }
            });
    }

    fetchWallpaperImage() {
        console.log('正在获取壁纸:', this.currentUser.wallpaper);

         this.http.get(`http://localhost:8080/images/${this.currentUser.wallpaper}`, { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response && response.imageUrl) {
                        setTimeout(() => {
                            this.currentUser.wallpaperPath = response.imageUrl;
                            console.log('壁纸路径已设置:', this.currentUser.wallpaperPath);
                            this.saveWallpaperToLocal();
                        }, 0);
                    } else {
                        console.warn('服务器响应缺少imageUrl字段');
                        this.useDefaultWallpaper();
                    }
                },
                error: (error) => {
                    console.error("获取壁纸失败:", error);

                    // 处理403错误，尝试获取默认壁纸
                    if (error.status === 403 && this.currentUser.wallpaper !== '唐朝长安') {
                        console.log('尝试使用默认壁纸');
                        this.currentUser.wallpaper = '唐朝长安';
                        this.fetchWallpaperImage();
                    } else {
                        this.errorMessage = `获取壁纸失败：${error.status}`;
                        this.useDefaultWallpaper();
                    }
                }
            });
    }

    // 添加一个使用默认壁纸的方法
    useDefaultWallpaper() {
        // 使用本地资源作为默认壁纸
        this.currentUser.wallpaperPath = '/assets/imgs/bg.jpg';
        console.log('已切换至默认壁纸');
    }

    onSearch() {
        this.HaveSearched = true;
        this.currentSearchText = this.searchText;
        this.DictWindowStack.push("SearchResult");
        if(this.authService.hasValidToken()) {
            this.http.post('http://localhost:8080/api/search-history',
                {
                    keyword: this.searchText,
                    searchTime: new Date(),
                    user: this.currentUser.username
                }, {observe: 'response'})
                .subscribe({
                    next: (response) => {
                        console.log('搜索历史记录添加成功', response);
                    },
                    error: (error) => {
                        if (this.authService.hasValidToken())
                            console.error('添加搜索历史记录失败', error);
                    }
                });
        }
        this.searchResults = [];
        for(let ch of this.searchText) {
            this.http.get('http://localhost:8080/character/getByKeyword?keyword=' + ch, {headers: this.headers})
                .subscribe({
                    next: (response: any) => {
                        if (response.code === 200) {
                            for(let i = 0; i < response.data.length; i++) {
                                this.searchResults.push(response.data[i]);
                            }
                            console.log('搜索结果:', this.searchResults);
                        } else {
                            console.error('搜索失败:', response.data);
                            this.isNotSearchResult = true;
                        }
                    },
                    error: (error) => {
                        console.error('搜索失败:', error);
                        this.isNotSearchResult = true;
                    }
                });
        }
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
            avatarAccessory: 'https://example.invalid/avatar.png',
            sex: '',
            level: 0,
            canLogin: true,
            language: "zh-CN",
            region: "CN",
            wallpaper: '唐朝长安',
            wallpaperPath: ''
        };
        this.SettingsWindowStack.clear();
        this.currentUserSettingPage = 'Login';
        this.SettingsWindowStack.push('userSetting');
        this.fetchWallpaperImage();
    }

    openAboutPart() {
        this.SettingsWindowStack.push("关于服务器");
        this.getSystemInfo();
    }

    setWallpaper(wallpaper: any) {
        console.log("设置壁纸:", wallpaper);
        this.currentUser.wallpaper = wallpaper.name;
        if(this.currentUser.id === -1) {
            this.currentUser.wallpaperPath = wallpaper.imageUrl;
            this.saveWallpaperToLocal();
        } else {
            this.http.put("http://localhost:8080/editUser",
                this.currentUser,
                {headers: this.headers}
            ).subscribe({
                next: (data: any) => {
                    if (data.code === 200) {
                        this.currentUser = data.data;
                        this.loadUserInfo();
                    } else {
                        this.errorMessage = data.data;
                    }
                },
                error: (error) => {
                    console.error("Error:", error);
                    this.errorMessage = "网络异常，请稍后再试";
                }
            });
        }
    }

    selectWallpaper(wallpaper: any) {
        this.setWallpaper(wallpaper);
    }

    getSystemInfo() {
        this.http.get('http://localhost:8080/api/system-info', { headers: this.headers })
            .subscribe({
                next: (data) => {
                    this.systemInfo = data;
                    console.log('System info:', this.systemInfo);
                },
                error: (error) => {
                    console.error('获取系统信息失败', error);
                    this.errorMessage = "获取系统信息失败";
                }
            });
    }

    loadSearchHistory() {
        if(this.authService.hasValidToken()) {
            this.http.get('http://localhost:8080/api/search-history?user=' + this.currentUser.username, { headers: this.headers })
                .subscribe({
                    next: (response) => {
                        if (response && Array.isArray(response)) {
                            this.searchHistory = [];
                            for(let i = 0; i < response.length; i++) {
                                this.searchHistory.push(response[i].keyword);
                            }
                        } else {
                            console.error('获取搜索历史失败:', response);
                        }
                    },
                    error: (error) => {
                        console.error('获取搜索历史失败:', error);
                    }
                });
        }
    }

    onUserManageWindowClose() {
        this.showUserManageWindow = false;
        this.UserManageWindowStack.clear();
        this.windowsStatus.userManageAlive = this.showUserManageWindow;
        this.selectedTagOnUserManage = 'userManage';
        this.topWindow = 'Desktop';
        if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
            this.isDockDisable = false;
        }
    }

    onUserManageWindowMinimize() {
        this.showUserManageWindow = false;
        this.topWindow = 'Desktop';
        this.windowsStatus.userManageAlive = this.showUserManageWindow;
        if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
            this.isDockDisable = false;
        }
    }

    onSiderBarToggle() {
        this.isDictSiderbarVisible = !this.isDictSiderbarVisible;
        console.log("侧边栏状态:", this.isDictSiderbarVisible);
    }

    onDictGoBack() {
        this.DictWindowStackTmp.push(this.DictWindowStack.top());
        this.DictWindowStack.pop();
    }

    onDictGoForward() {
        this.DictWindowStack.push(this.DictWindowStackTmp.top());
        this.DictWindowStackTmp.pop();
    }

    SelectedThisWord(character: any) {
        this.SelectedWord = character;
        this.DictWindowStack.push(this.SelectedWord.character);
        this.DictWindowStackTmp.clear();
        this.http.get('http://localhost:8080/ExampleSentence/getByCharHashId?charHashId=' + this.SelectedWord.charHashId, { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response.code === 200) {
                        this.exampleSentencesOfSelectedWord = response.data;
                        console.log('例句:', this.exampleSentencesOfSelectedWord);
                    } else {
                        console.error('获取例句失败:', response.message);
                    }
                },
                error: (error) => {
                    console.error('获取例句失败:', error);
                }
            });
        this.http.get('http://localhost:8080/Phrase/getByCharHashId?charHashId=' + this.SelectedWord.charHashId, { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response.code === 200) {
                        this.phrasesOfSelectedWord = response.data;
                        console.log('例句:', this.phrasesOfSelectedWord);
                    } else {
                        console.error('获取例句失败:', response.message);
                    }
                },
                error: (error) => {
                    console.error('获取例句失败:', error);
                }
            });
    }

    onDockVisibilityChange(isVisible: boolean) {
        if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
            this.isDockDisable = isVisible;
        }
    }

    editorCreated($event: any) {
        this.editor = $event;
    }

    ViewCreated($event: any) {
        this.viewer = $event;
    }

    onSaveLiterature() {
        console.log(this.editor.root.innerHTML);
    }

    switchLanguage(lang: string) {
        this.translate.use(lang);
    }
}


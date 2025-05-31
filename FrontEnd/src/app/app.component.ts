/**
 * Copyright (C) 2025 Yan Zhizhong
 * This program comes with ABSOLUTELY NO WARRANTY; for details type 'show w'.
 * This is free software, and you are welcome to redistribute it under certain conditions;
 * type 'show c' for details.
 */

import {ChangeDetectorRef, Component, ElementRef, Inject, PLATFORM_ID, ViewChild} from '@angular/core';
import { NgxEchartsDirective, provideEchartsCore, ThemeOption } from 'ngx-echarts';
import {DockbarComponent} from './component/dockbar/dockbar.component';
import {TopbarComponent} from './component/topbar/topbar.component';
import LinearGradient from 'zrender/lib/graphic/LinearGradient';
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
import * as echarts from 'echarts/core';
import { BarChart } from 'echarts/charts';
import { GridComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import type { ECElementEvent, ECharts, EChartsCoreOption } from 'echarts/core';
import {CharacterService} from './Service/CharacterService';
import {OverlayComponent} from './component/overlay/overlay.component';
import { BaseChartDirective, provideCharts, withDefaultRegisterables } from 'ng2-charts';
import { EChartsOption } from 'echarts/types/dist/echarts';
import {Literature} from './class/Literatures';
import {TTSService} from './Service/TTSService';

echarts.use([BarChart, GridComponent, CanvasRenderer]);

@Component({
    selector: 'app-root',
    imports: [DockbarComponent, TopbarComponent, WindowComponent, CommonModule, AvatarComponent, FormsModule, OverlayComponent,
        QuillModule, TranslateModule, NgxEchartsDirective, BaseChartDirective ],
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
    isDictSiderbarVisible: boolean = true;
    isDataStatusSiderbarVisible: boolean = true;
    editor: any;
    options!: EChartsCoreOption;
    options1!: EChartsOption;
    CharWhichUsingInSentenceTop20DataAxis: any[] = [];
    CharWhichUsingInSentenceTop20Data: any[] = []
    quill: any;
    viewer: any;
    selectedFile: File | null = null;
    currentTime: string = "";
    isClickGlassInDictManager: boolean = false;
    searchWordInDictManager: string = '';
    usersInUserManage: any[] = [];
    userGroups: string[] = ['系统管理员', '普通用户', '教授', '社区管理员', '词条管理员']; // 用户组列表
    selectedUserGroup: string = ''; // 保存选中的用户组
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
                private authService: AuthService,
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
    selectedEntryNeedEdit: any;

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
    CharaterCount: number = 0;
    ExampleSentenceCount: number = 0;
    overlays: {
        title: string,
        message: string,
        icon: string
    }[] = [];

    // create a stack
    SystemPanelStack = new EmulationStack();
    DictWindowStack = new EmulationStack();
    DictWindowStackTmp = new EmulationStack();
    SettingsWindowStack = new EmulationStack();
    UserManageWindowStack = new EmulationStack();
    DataStatusStack = new EmulationStack();
    DataStatusStackTmp = new EmulationStack();
    DictManagerStack = new EmulationStack();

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
    showDictManageWindow: boolean = false;
    showDictWindow: boolean = false;
    showUserManageWindow: boolean = false;
    showDataStatusWindow: boolean = false;
    isDictMaximized: boolean = false;
    showSourceCodeWindow: boolean = false;
    showSystemPanelWindow: boolean = false;

    newLiteratureTitle = "";

    selectedTag: 'userSetting' | 'Appearance' | 'Accessibility' | 'wallpaper' | 'General' | 'Language' |
        'desktopAndDock' | 'PrivacyAndSecurity' | 'controlCenter' | 'SiriAndSpotlight' | '' = 'General';

    wallpapers: any[] = [];
    AvatarAccessories: any[] = [];

    errorMessage: string = '';

    selectedTagOnUserManage: 'userManage' | 'userGroup' = 'userManage';
    selectedTagOnDataStatus: "WordFrequencyTable" | "ExampleAndLiteratureInclusionStatisticsTable" | "StatisticsChartOfCantoneseRecordedInThe1782Edition" | "StatisticsChartOfCantoneseWrittenFormInclusion" | "StatisticsChartOfCantoneseSpokenFormInclusion" = "WordFrequencyTable";
    selectedTagOnSystemPanel: 'Overview' | 'AvatarAccessoryManager' | 'SystemSetting' = 'Overview';

    SelectedWord: any = '';
    selectedLiterature: any = '';

    passwordConfirm: any;

    searchHistory: any[] = [];

    searchResults: any[] = [];

    newCharacters: any[] = [];
    currentCharactersOnDictManager: any[] = [];
    newExampleSentences: any[] = [];
    newExampleSentencesOnDictManager: any[] = [];

    exampleSentencesOfSelectedWord: any;
    phrasesOfSelectedWord: any;
    additionalPronunciationNew: { id: number, region: string; pronunciation1: string }[] = [];
    additionalPronunciationNewId: number = 0;
    additionalPronunciation: { id: number, region: string; pronunciation1: string }[] = [];
    additionalPhrasesNew: { id: number, phrase: string; meaning: string }[] = [];
    additionalPhrasesNewId: number = 0;
    additionalExampleSentencesNew: { id: number, exampleSentence: string; source: string }[] = [];
    additionalLiteraturesOfSelectChar: Literature[] = [];
    additionalExampleSentencesNewId: number = 0;
    additionalPhrases: any;
    LiteraturesOfSelectChar: Literature[] = [];
    contributorsOfSelectedWord: any;
    isAddPhrases: boolean = false;
    isAddPronunciation: boolean = false;
    isAddExampleSentence: boolean = false;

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
        if (this.authService.hasValidToken()) {
            // 如果有有效令牌，获取用户信息
            console.debug("令牌有效，加载用户信息");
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
                    this.loadAllUsers();
                }
            } else if (message === 'dictionaryManage') {
                this.topWindow = 'DictManage';
                this.showDictManageWindow = !this.showDictManageWindow;
                this.windowsStatus.dictManageAlive = this.showDictManageWindow;
                if (this.DictManagerStack.size() === 0) {
                    this.DictManagerStack.push('EntriesManagement');
                }
                this.loadNewCharacters();
            } else if (message === 'dataStatus') {
                this.topWindow = 'DataStatus';
                this.showDataStatusWindow = !this.showDataStatusWindow;
                this.windowsStatus.DataStatusAlive = this.showDataStatusWindow;
                if (this.DataStatusStack.size() === 0) {
                    this.selectedTagOnDataStatus = 'WordFrequencyTable';
                    this.DataStatusStack.push('WordFrequencyTable');
                }
                this.loadCharWhichUsingInSentenceTop20();
            } else if (message == 'SourceCode') {
                this.topWindow = 'SourceCode';
                this.showSourceCodeWindow = !this.showSourceCodeWindow;
                this.windowsStatus.sourceCodeAlive = this.showSourceCodeWindow;
            } else if (message == 'SystemPanel') {
                this.topWindow = 'SystemPanel';
                this.SystemPanelStack.push('Overview');
                this.getSystemInfo();
                this.showSystemPanelWindow = !this.showSystemPanelWindow;
                this.windowsStatus.systemPanelAlive = this.showSystemPanelWindow;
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
        this.translateZHCNToZHTW("统");
    }

    loadAllImages() {
        this.http.get('http://localhost:8080/images', { headers: this.headers })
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

    loadDataCount() {
        this.http.get('http://localhost:8080/character/countCharacter', { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response) {
                        this.CharaterCount = response.data;
                    } else {
                        console.error('获取数据失败:', response);
                    }
                },
                error: (error) => {
                    console.error('获取数据失败:', error);
                }
            });
        this.http.get('http://localhost:8080/ExampleSentence/countExampleSentence', { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response) {
                        this.ExampleSentenceCount = response.data;
                    } else {
                        console.error('获取数据失败:', response);
                    }
                },
                error: (error) => {
                    console.error('获取数据失败:', error);
                }
            });
    }

    saveWallpaperToLocal() {
        if (isPlatformBrowser(this.platformId)) {
            localStorage.setItem("DesktopWallpaper", this.currentUser.wallpaperPath);
            localStorage.setItem("DesktopWallpaperName", this.currentUser.wallpaper);
        }
    }

    loadNewCharacters() {
        this.http.get('http://localhost:8080/character/NewCharacter', { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response) {
                        this.newCharacters = response.data;
                        // this.newCharacters前5个
                        this.newCharacters = this.newCharacters.slice(0, 5);
                        this.currentCharactersOnDictManager = response.data
                    } else {
                        console.error('获取新词失败:', response);
                    }
                },
                error: (error) => {
                    console.error('获取新词失败:', error);
                }
            });
    }

    translateZHCNToZHTW(char: string) {

    }

    loadCharWhichUsingInSentenceTop20() {
        this.http.get('http://localhost:8080/character/CharWhichUsingInSentenceTop20', { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response) {
                        this.CharWhichUsingInSentenceTop20Data = [];
                        this.CharWhichUsingInSentenceTop20DataAxis = [];
                        let yMax = 0;
                        // @ts-ignore
                        for(let i = 0; i < response.data.length; i++) {
                            this.CharWhichUsingInSentenceTop20DataAxis.push(response.data.at(i).at(0));
                            this.CharWhichUsingInSentenceTop20Data.push(response.data.at(i).at(1));
                            if (response.data.at(i).at(1) > yMax) {
                                yMax = response.data.at(i).at(1);
                            }
                        }
                        yMax += 100;
                        const dataShadow = [];
                        const data = this.CharWhichUsingInSentenceTop20Data;

                        for (let i = 0; i < this.CharWhichUsingInSentenceTop20Data.length; i++) {
                            dataShadow.push(yMax);
                        }

                        this.options = {
                            title: {
                                text: 'Check Console for Events',
                            },
                            xAxis: {
                                data: this.CharWhichUsingInSentenceTop20DataAxis,
                                axisLabel: {
                                    inside: true,
                                    color: '#fff',
                                },
                                axisTick: {
                                    show: false,
                                },
                                axisLine: {
                                    show: false,
                                },
                                z: 10,
                            },
                            yAxis: {
                                axisLine: {
                                    show: false,
                                },
                                axisTick: {
                                    show: false,
                                },
                                axisLabel: {
                                    color: '#999',
                                },
                            },
                            dataZoom: [
                                {
                                    type: 'inside',
                                },
                            ],
                            series: [
                                {
                                    // For shadow
                                    type: 'bar',
                                    itemStyle: {
                                        color: 'rgba(0,0,0,0.05)',
                                    },
                                    barGap: '-100%',
                                    barCategoryGap: '40%',
                                    data: dataShadow,
                                    animation: false,
                                },
                                {
                                    type: 'bar',
                                    itemStyle: {
                                        color: new LinearGradient(0, 0, 0, 1, [
                                            {offset: 0, color: '#83bff6'},
                                            {offset: 0.5, color: '#188df0'},
                                            {offset: 1, color: '#188df0'},
                                        ]),
                                    },
                                    emphasis: {
                                        itemStyle: {
                                            color: new LinearGradient(0, 0, 0, 1, [
                                                {offset: 0, color: '#2378f7'},
                                                {offset: 0.7, color: '#2378f7'},
                                                {offset: 1, color: '#83bff6'},
                                            ]),
                                        },
                                    },
                                    data,
                                },
                            ],
                        };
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
                        this.newExampleSentencesOnDictManager = response.data;
                        this.newExampleSentences = this.newExampleSentencesOnDictManager.slice(0, 5);
                        console.debug(this.newExampleSentences);
                    } else {
                        console.error('获取新句子失败:', response);
                    }
                },
                error: (error) => {
                    console.error('获取新句子失败:', error);
                }
            });
    }

    loadStatisticsChartOfCantoneseRecordedInThe1782Edition() {
        this.options1 = {
            title: {
                text: 'Referer of a Website',
                subtext: 'Fake Data',
                left: 'center'
            },
            tooltip: {
                trigger: 'item'
            },
            legend: {
                orient: 'vertical',
                left: 'left'
            },
            series: [
                {
                    name: 'Access From',
                    type: 'pie',
                    radius: '50%',
                    data: [
                        { value: 1048, name: 'Search Engine' },
                        { value: 735, name: 'Direct' },
                        { value: 580, name: 'Email' },
                        { value: 484, name: 'Union Ads' },
                        { value: 300, name: 'Video Ads' }
                    ],
                    emphasis: {
                        itemStyle: {
                            shadowBlur: 10,
                            shadowOffsetX: 0,
                            shadowColor: 'rgba(0, 0, 0, 0.5)'
                        }
                    }
                }
            ]
        };

    }

    loadUserInfo() {
        const token = this.authService.getToken();
        const userid = this.authService.getUserId();
        let tmpWallpaperPath = this.currentUser.wallpaperPath;
        if (this.authService.hasValidToken()) {
            this.http.get(`http://localhost:8080/user/${userid}`, { headers: this.headers })
                .subscribe({
                    next: (response: any) => {
                        if (response.id) {
                            this.currentUser = response;
                        } else if (response.code === 200) {
                            this.currentUser = response.data;
                            this.switchLanguage(this.currentUser.language);
                            if (!this.currentUser.avatar.startsWith("https://") && !this.currentUser.avatar.startsWith("http://")) {
                                this.originAvatar = "http://localhost:8080/file/avatar/load/" + this.currentUser.avatar;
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

    onBrowserWindowClose() {
        this.showBrowserWindow = false;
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

    selectTagOnDict(selectedItem: string) {
        this.DictWindowStack.clear();
        this.selectedTagOnDict = selectedItem as 'CommonSearch' | 'Radical' | 'Pinyin' | 'she' | 'class' | 'tone' | 'rhyme' | 'deng' | 'hoo' | 'acoustical';
        this.DictWindowStack.push(this.selectedTagOnDict);
        this.HaveSearched = false;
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

    selectTagOnDataStatus(selectedItem: string) {
        this.DataStatusStack.clear();
        this.selectedTagOnDataStatus = selectedItem as "WordFrequencyTable" | "ExampleAndLiteratureInclusionStatisticsTable" | "StatisticsChartOfCantoneseRecordedInThe1782Edition" | "StatisticsChartOfCantoneseWrittenFormInclusion" | "StatisticsChartOfCantoneseSpokenFormInclusion";
        this.DataStatusStack.push(this.selectedTagOnDataStatus);
        if (this.selectedTagOnDataStatus === 'WordFrequencyTable') {
            this.loadCharWhichUsingInSentenceTop20();
        } else if (this.selectedTagOnDataStatus === 'ExampleAndLiteratureInclusionStatisticsTable') {
            this.loadDataCount();
        } else if (this.selectedTagOnDataStatus === 'StatisticsChartOfCantoneseRecordedInThe1782Edition') {
            this.loadStatisticsChartOfCantoneseRecordedInThe1782Edition();
        }
        console.debug(this.selectedTagOnDataStatus);
    }

    login() {

    }

    onWindowClose(windowName: string) {
        switch (windowName) {
            case 'Dict':
            case 'Dictionary':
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
                break;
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
            case 'DictManage':
                this.showDictManageWindow = false;
                this.windowsStatus.dictManageAlive = this.showDictManageWindow;
                this.windowsStatus.dictionaryManageMaximized = false;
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
            case 'DataStatus':
                this.showDataStatusWindow = false;
                this.windowsStatus.DataStatusAlive = this.showDataStatusWindow;
                this.windowsStatus.DataStatusMaximized = false;
                this.DataStatusStack.clear();
                this.selectedTagOnDataStatus = 'WordFrequencyTable';
                this.topWindow = 'Desktop';
                if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
                    this.isDockDisable = false;
                }
                break;
            case 'SystemPanel':
                this.showSystemPanelWindow = false;
                this.windowsStatus.systemPanelAlive = this.showSystemPanelWindow;
                this.windowsStatus.systemPanelMaximized = false;
                this.SystemPanelStack.clear();
                this.selectedTagOnSystemPanel = 'Overview';
                this.topWindow = 'Desktop';
                if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
                    this.isDockDisable = false;
                }
                break;
        }
    }

    onWindowMinimize(windowName: string) {
        switch (windowName) {
            case 'Dict':
            case 'Dictionary':
                this.showDictWindow = false;
                this.windowsStatus.dictionaryAlive = this.showDictWindow;
                if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
                    this.isDockDisable = false;
                }
                break;
            case 'DictManage':
                this.showDictManageWindow = false;
                this.windowsStatus.dictManageAlive = this.showDictManageWindow;
                this.topWindow = 'Desktop';
                if(!this.windowsStatus.anyWindowIsMaximizedAndAlive()) {
                    this.isDockDisable = false;
                }
                break;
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
            case 'DataStatus':
                this.showDataStatusWindow = false;
                this.windowsStatus.DataStatusAlive = this.showDataStatusWindow;
                this.topWindow = 'Desktop';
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
            case 'SystemPanel':
                this.showSystemPanelWindow = false;
                this.windowsStatus.systemPanelAlive = this.showSystemPanelWindow;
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
                this.authService.validateToken().subscribe(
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
        this.http.post('http://localhost:8080/user/login',
            {username: this.username, password: this.password}, { observe: 'response' })
            .subscribe({
                next: (response) => {
                    console.info('登录成功', response);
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

    getWallpaper() {
        console.info('获取用户壁纸，用户ID:', this.currentUser.id);
        this.http.get(`http://localhost:8080/user/${this.currentUser.id}`, { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    this.currentUser = response.data;
                    if (this.currentUser && this.currentUser.wallpaper) {
                        this.fetchWallpaperImage();
                    }
                },
                error: (error) => {
                }
            });
    }

    fetchWallpaperImage() {
        console.info('正在获取壁纸:', this.currentUser.wallpaper);

         this.http.get(`http://localhost:8080/images/${this.currentUser.wallpaper}`, { headers: this.headers })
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
                        console.info('搜索历史记录添加成功', response);
                    },
                    error: (error) => {
                        if (this.authService.hasValidToken())
                            console.error('添加搜索历史记录失败', error);
                    }
                });
        }
        this.searchResults = [];
        for(let ch of this.searchText) {
            const url = "http://localhost:8080/character/getByKeyword?keyword=";
            this.http.get(url + ch, {headers: this.headers})
                .subscribe({
                    next: (response: any) => {
                        if (response.code === 200) {
                            for(let i = 0; i < response.data.length; i++) {
                                this.searchResults.push(response.data.at(i));
                            }
                            console.debug('搜索结果:', response.data);
                        } else {
                            console.error('获取搜索结果失败:', response.message);
                        }
                    },
                    error: (error) => {
                        console.error('获取搜索结果失败:', error);
                    }
                });
            this.http.post('http://localhost:8080/character/toTraditional?character='+ch, {observe: 'response'})
                .subscribe({
                    next: (response: any) => {
                        if (response.code === 200) {
                            this.http.get(url + response.data, {headers: this.headers})
                                .subscribe({
                                    next: (response: any) => {
                                        if (response.code === 200) {
                                            for(let i = 0; i < response.data.length; i++) {
                                                if(this.searchResults.findIndex((item: any) => item.id === response.data.at(i).id) === -1)
                                                    this.searchResults.push(response.data.at(i));
                                            }
                                            console.debug('搜索结果:', response.data);
                                        } else {
                                            console.error('获取搜索结果失败:', response.message);
                                        }
                                    },
                                    error: (error) => {
                                        console.error('获取搜索结果失败:', error);
                                    }
                                });
                        } else {
                            console.error("翻译失败，服务器返回错误");
                        }
                    },
                    error: (error) => {
                        console.error('翻译失败', error);
                        if (error.error instanceof Error) {
                            console.error(`客户端错误: ${error.error.message}`);
                        } else {
                            try {
                                const errorObj = error.error;
                                console.error(errorObj.message || "服务器错误");
                            } catch (e) {
                                console.error("无法解析错误信息");
                            }
                        }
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

    openAboutPart() {
        this.SettingsWindowStack.push("关于服务器");
        this.getSystemInfo();
    }

    editUserInfo() {
        this.http.put("http://localhost:8080/editUser",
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
        this.http.get('http://localhost:8080/api/system-info', { headers: this.headers })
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

    onUserManageWindowMaximize(e: any) {
        this.isDockDisable = e;
        this.windowsStatus.dictionaryManageMaximized = true;
    }

    onSiderBarToggle(windowName: string) {
        switch (windowName) {
            case 'Dict':
                this.isDictSiderbarVisible = !this.isDictSiderbarVisible;
                console.debug("侧边栏状态:", this.isDictSiderbarVisible);
                break;
            case 'DataStatus':
                this.isDataStatusSiderbarVisible = !this.isDataStatusSiderbarVisible;
                console.debug("侧边栏状态:", this.isDataStatusSiderbarVisible);
                break;
        }
    }

    onDictGoBack() {
        if (this.DictWindowStack.size() > 1) {
            this.DictWindowStackTmp.push(this.DictWindowStack.top());
            this.DictWindowStack.pop();
        }
    }

    onDictGoForward() {
        if(this.DictWindowStackTmp.size() > 1) {
            this.DictWindowStack.push(this.DictWindowStackTmp.top());
            this.DictWindowStackTmp.pop();
        }
    }

    onDataStatusGoBack() {
        if (this.DataStatusStack.size() > 1) {
            this.DataStatusStackTmp.push(this.DataStatusStack.top());
            this.DataStatusStack.pop();
        }
    }

    onDataStatusGoForward() {
        if(this.DataStatusStackTmp.size() > 1) {
            this.DataStatusStack.push(this.DataStatusStackTmp.top());
            this.DataStatusStackTmp.pop();
        }
    }

    SelectedThisWord(character: any) {
        this.SelectedWord = character;
        this.DictWindowStack.push(this.SelectedWord.character);
        this.DictWindowStackTmp.clear();
        this.isAddPhrases = false;
        this.isAddPronunciation = false;
        this.additionalPhrasesNew = [];
        this.additionalPronunciationNew = [];
        this.additionalPhrasesNewId = 0;
        this.additionalPronunciationNewId = 0;
        this.http.get('http://localhost:8080/ExampleSentence/getByCharHashId?charHashId=' + this.SelectedWord.charHashId, { headers: this.headers })
            .subscribe({
                next: (response: any) => {
                    if (response.code === 200) {
                        this.exampleSentencesOfSelectedWord = response.data;
                        console.debug('例句:', this.exampleSentencesOfSelectedWord);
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
                        console.debug('例句:', this.phrasesOfSelectedWord);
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
        console.debug(this.editor.root.innerHTML);
    }

    switchLanguage(lang: string) {
        this.translate.use(lang);
    }

    onChartEvent(event: ECElementEvent | ECharts, type: string) {
        console.debug('chart event:', type, event);
    }

    refreshSourceCodeiFrame() {
        const iframe = this.sourceCodeiFrame.nativeElement as HTMLIFrameElement;
        let tmp = iframe.src;
        iframe.src = "";
        iframe.src = tmp;
        console.debug('iframe 已尝试刷新');
    }

    addEmptyPhrase() {
        this.isAddPhrases = true;
        this.additionalPhrasesNew.push({ id: this.additionalPhrasesNewId, phrase: '', meaning: '' });
        this.additionalPhrasesNewId += 1;
    }

    deleteTmpPhrase(id: number) {
        const index = this.additionalPhrasesNew.findIndex((phrase) => phrase.id === id);
        if (index !== -1) {
            this.additionalPhrasesNew.splice(index, 1);
        }
        if (this.additionalPhrasesNew.length === 0) {
            this.isAddPhrases = false;
            this.additionalPhrasesNewId = 0;
        }
    }

    deleteTmpPronunciation(id: number) {
        const index = this.additionalPronunciation.findIndex((pronunciation) => pronunciation.id === id);
        if (index !== -1) {
            this.additionalPronunciation.splice(index, 1);
        }
        if (this.additionalPronunciation.length === 0) {
            this.isAddPronunciation = false;
            this.additionalPronunciationNewId = 0;
        }
    }

    addEmptyPronunciation() {
        this.isAddPronunciation = true;
        this.additionalPronunciation.push({ id: this.additionalPronunciationNewId, region: '', pronunciation1: '' });
        this.additionalPronunciationNewId += 1;
    }

    saveNewPronunciation() {

    }

    saveNewPhrase() {

    }

    deleteTmpExampleSentence(id: number) {
        const index = this.additionalExampleSentencesNew.findIndex((exampleSentence) => exampleSentence.id === id);
        if (index !== -1) {
            this.additionalExampleSentencesNew.splice(index, 1);
        }
        if (this.additionalExampleSentencesNew.length === 0) {
            this.isAddExampleSentence = false;
            this.additionalExampleSentencesNewId = 0;
        }
    }

    addEmptyExampleSentence() {
        this.isAddExampleSentence = true;
        this.additionalExampleSentencesNew.push({ id: this.additionalExampleSentencesNewId, exampleSentence: '', source: '' });
        this.additionalExampleSentencesNewId += 1;
    }

    saveNewExampleSentence() {

    }

    addNewLiterature() {
        this.DictWindowStack.push("AddNewLiterature");
    }

    editThisEntry() {
        this.DictWindowStack.push(this.SelectedWord.character +  " - edit");
        console.debug("编辑词条:", this.SelectedWord);
        console.debug(this.DictWindowStack);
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

            this.http.post('http://localhost:8080/file/avatar/upload', formData, { responseType: 'text' }).subscribe({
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
        this.http.get('http://localhost:8080/AvatarAccessory/getAll', { headers: this.headers })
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

    selectTagOnSystemPanel(item: string) {
        this.SystemPanelStack.clear();
        this.selectedTagOnSystemPanel = item as 'Overview' | 'AvatarAccessoryManager' | 'SystemSetting';
        this.SystemPanelStack.push(this.selectedTagOnSystemPanel);
        switch (this.selectedTagOnSystemPanel) {
            case 'Overview':
                this.getSystemInfo();
                break;
            case "AvatarAccessoryManager":
                this.loadAvatarAccessory();
                break;
        }
    }

    onDictManagerButtonClick(itemType: 'SearchButton' | 'EntriesManagementContent', item: any) {
        console.debug('DictManagerButton clicked:', itemType, item);
        if (itemType === 'SearchButton') {
            if(item === 'EnterSearch') {
                if (this.isClickGlassInDictManager && this.searchInputElement) {
                    let searchInput1 = (this.searchInputElement.nativeElement as HTMLInputElement).getAttribute('ng-reflect-model');
                    console.debug('Search input value:', searchInput1);
                    this.http.get("http://localhost:8080/character/getByKeyword?keyword=" + searchInput1, {headers: this.headers})
                        .subscribe({
                            next: (response: any) => {
                                if (response.code === 200) {
                                    this.currentCharactersOnDictManager = response.data;
                                } else {
                                    console.error('获取搜索结果失败:', response.message);
                                }
                            },
                            error: (error) => {
                                console.error('获取搜索结果失败:', error);
                                this.currentCharactersOnDictManager = [];
                            }
                        });
                }
            }
            this.isClickGlassInDictManager = !this.isClickGlassInDictManager;
            this.cdr.detectChanges(); // 手动触发变更检测
            if (this.isClickGlassInDictManager && this.searchInputElement) {
                const searchInput = this.searchInputElement.nativeElement as HTMLInputElement;
                searchInput.focus();
            }
        } else if (itemType === 'EntriesManagementContent') {
            this.selectedEntryNeedEdit = item;
            this.DictManagerStack.push('EditEntry');
        }
    }

    selectTagOnDictManage(item: string) {
        this.DictManagerStack.clear();
        let selectedItem = item as 'EntriesManagement' | 'PhrasesManagement' | 'LiteraturesManagement' | 'ExampleSentencesManagement' | 'CharactersManagement';
        this.DictManagerStack.push(selectedItem);
        if (selectedItem === 'CharactersManagement') {
            this.loadNewCharacters();
        } else if (selectedItem === 'EntriesManagement') {
            this.loadCharWhichUsingInSentenceTop20();
        } else if (selectedItem === 'PhrasesManagement') {
            this.loadPhraseTop20();
        } else if (selectedItem === 'LiteraturesManagement') {
            this.loadLiteratureTop20();
        } else if (selectedItem === 'ExampleSentencesManagement') {
            this.loadNewExampleSentences();
        }
    }

    private loadPhraseTop20() {

    }

    private loadLiteratureTop20() {

    }

    onOverlayClose(overlay: any) {

    }

    loadAllUsers() {
        this.http.get('http://localhost:8080/user', { headers: this.headers })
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
            this.http.put(`http://localhost:8080/editUser`, newUser, { headers: this.headers })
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
        this.http.delete(`http://localhost:8080/user/${id}`, { headers: this.headers })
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

    onUserGroupChange($event: Event, currentUser: any) {
        const selectElement = $event.target as HTMLSelectElement;
        this.selectedUserGroup = selectElement.value;
        currentUser.role = this.selectedUserGroup;
        this.http.put(`http://localhost:8080/editUser`, currentUser, { headers: this.headers })
            .subscribe(
                {
                    next: (response: any) => {
                        if (response.code === 200) {
                            this.loadAllUsers();
                        } else {
                            this.errorMessage = response.message || "修改用户组失败";
                        }
                    },
                    error: (error) => {
                        console.error('修改用户组失败:', error);
                        this.errorMessage = "网络异常，修改失败";
                    }
                }
            );
    }

    addUser() {
        if (this.newUser.password.length < 6 || this.newUser.password.length > 16) {
            alert("密码长度必须在6到16个字符之间");
            return;
        } else if(this.newUser.password !== this.newUser.confirmPassword) {
            alert("两次输入的密码不一致");
            return;
        }
        this.http.post('http://localhost:8080/user/register',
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

    deleteLiterature(id: number) {
        this.additionalLiteraturesOfSelectChar.splice(this.additionalLiteraturesOfSelectChar.findIndex((item) => item.id === id), 1);
    }

    addEmptyLiterature1() {
        this.additionalLiteraturesOfSelectChar.push({
            id: this.additionalLiteraturesOfSelectChar.length + 1,
            PrimaryResponsiblePerson: '',
            paperTitle: '',
            type: '',
            publishLocation: '',
            publisher: '',
            yearOfPublication: '',
            url: ''
        });
    }

    saveNewLiterature1() {

    }
}

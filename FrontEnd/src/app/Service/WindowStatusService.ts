import { Injectable } from "@angular/core";

@Injectable({
    providedIn: 'root' // 表示该服务在整个应用程序中可用
})

export class WindowStatusService {
    dictionaryMaximized: boolean = false;
    settingsMaximized: boolean = false;
    userManageMaximized: boolean = false;
    dictionaryManageMaximized: boolean = false;
    DataStatusMaximized: boolean = false;
    dictManageMaximized: boolean = false;
    sourceCodeMaximized: boolean = false;
    systemPanelMaximized: boolean = false;

    dictionaryAlive: boolean = false;
    settingsAlive: boolean = false;
    userManageAlive: boolean = false;
    dictionaryManageAlive: boolean = false;
    DataStatusAlive: boolean = false;
    dictManageAlive: boolean = false;
    sourceCodeAlive: boolean = false;
    systemPanelAlive: boolean = false;

    dictionaryIsMaximizedAndAlive(): boolean {
        return this.dictionaryMaximized && this.dictionaryAlive;
    }

    settingsIsMaximizedAndAlive(): boolean {
        return this.settingsMaximized && this.settingsAlive;
    }

    userManageIsMaximizedAndAlive(): boolean {
        return this.userManageMaximized && this.userManageAlive;
    }

    dictionaryManageIsMaximizedAndAlive(): boolean {
        return this.dictionaryManageMaximized && this.dictionaryManageAlive;
    }

    DataStatusIsMaximizedAndAlive(): boolean {
        return this.DataStatusMaximized && this.DataStatusAlive;
    }

    DictionaryManageIsMaximizedAndAlive(): boolean {
        return this.dictionaryManageAlive && this.dictManageMaximized;
    }

    sourceCodeIsMaximizedAndAlive(): boolean {
        return this.sourceCodeMaximized && this.sourceCodeAlive;
    }

    anyWindowIsMaximizedAndAlive(): boolean {
        return this.dictionaryIsMaximizedAndAlive() ||
            this.settingsIsMaximizedAndAlive() ||
            this.userManageIsMaximizedAndAlive() ||
            this.dictionaryManageIsMaximizedAndAlive() ||
            this.DataStatusIsMaximizedAndAlive() ||
            this.DictionaryManageIsMaximizedAndAlive() ||
            this.sourceCodeIsMaximizedAndAlive();
    }
}

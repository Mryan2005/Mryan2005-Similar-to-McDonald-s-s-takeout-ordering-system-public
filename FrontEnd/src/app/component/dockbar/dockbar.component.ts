import { Component, Input } from '@angular/core';
import { DataService } from '../../Service/DataService';
import { CommonModule } from '@angular/common';
import {WindowStatusService} from '../../Service/WindowStatusService';

@Component({
    imports: [CommonModule],
    selector: 'app-dockbar', standalone: true,
    templateUrl: './dockbar.component.html',
    styleUrl: './dockbar.component.scss'
})
export class DockbarComponent {
    @Input() isDockDisable: boolean = false;
    constructor(private dataService: DataService) {}

    clickDictionary(): void {
        this.dataService.sendMessage('dictionary');
    }

    clickSettings(): void {
        this.dataService.sendMessage('setting');
    }

    clickUserManage() {
        this.dataService.sendMessage('userManage');
    }
}

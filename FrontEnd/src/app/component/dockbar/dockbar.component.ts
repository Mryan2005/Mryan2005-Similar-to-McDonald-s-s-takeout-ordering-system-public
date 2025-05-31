import { Component, EventEmitter, Input, Output } from '@angular/core';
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

    @Input() Role: string = '';
    @Input() isDockDisable: boolean = false;
    @Output() onItemClicked: EventEmitter<string> = new EventEmitter<string>();

    constructor(private dataService: DataService) {}

    onItemClick(item: string): void {
        this.onItemClicked.emit(item);
        this.dataService.sendMessage(item);
    }
}

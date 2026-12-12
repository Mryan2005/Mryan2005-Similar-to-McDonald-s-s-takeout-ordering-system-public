import {Component, EventEmitter, Input, Output} from '@angular/core';
import {CommonModule} from '@angular/common';

export type DesktopWindow = 'Settings' | 'Menu' | 'Employees' | 'SourceCode';

@Component({
    imports: [CommonModule],
    selector: 'app-dockbar',
    templateUrl: './dockbar.component.html',
    styleUrl: './dockbar.component.scss'
})
export class DockbarComponent {
    @Input() signedIn = false;
    @Input() admin = false;
    @Input() isDockDisable = false;
    @Output() onItemClicked = new EventEmitter<DesktopWindow>();
}

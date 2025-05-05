import { Component } from '@angular/core';
import { AvatarComponent } from '../../component/avatar/avatar.component';
import { DockbarComponent } from '../../component/dockbar/dockbar.component';
import { CommonModule } from '@angular/common';
import {TopbarComponent} from '../../component/topbar/topbar.component';
import {WindowComponent} from '../../component/window/window.component';

@Component({
  selector: 'app-componentlist',
    imports: [
        AvatarComponent,
        DockbarComponent,
        CommonModule,
        TopbarComponent,
        WindowComponent
    ],
  templateUrl: './componentlist.component.html',
  styleUrl: './componentlist.component.scss'
})
export class ComponentlistComponent {
  showDockbar: boolean = false;
    showTopbar: boolean = false;
    showBrowserWindow: boolean = false;

}

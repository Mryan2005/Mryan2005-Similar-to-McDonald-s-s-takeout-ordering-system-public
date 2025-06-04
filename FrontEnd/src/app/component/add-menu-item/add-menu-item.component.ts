import {Component, EventEmitter, Output} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {MenuItem} from '../../class/MenuItem';

@Component({
  selector: 'app-add-menu-item',
    imports: [
        FormsModule
    ],
  templateUrl: './add-menu-item.component.html',
  styleUrl: './add-menu-item.component.scss'
})
export class AddMenuItemComponent {

    @Output() menuItemAdded: EventEmitter<MenuItem> = new EventEmitter<MenuItem>();
    @Output() menuItemImageSelected: EventEmitter<File> = new EventEmitter<File>();

    newMenuItem: MenuItem = {
        id: 0,
        name: '',
        description: '',
        price: 0,
        category: '',
        isAvailable: true,
        createdAt: new Date(),
        updatedAt: new Date(),
    }

    onMenuItemImageSelected($event: Event) {
        this.menuItemImageSelected.emit();
    }

    addMenuItem() {
        this.menuItemAdded.emit();
    }
}

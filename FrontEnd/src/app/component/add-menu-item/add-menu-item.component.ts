import {Component, EventEmitter, Input, Output} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {NewDish} from '../../class/MenuItem';

@Component({
    selector: 'app-add-menu-item',
    imports: [FormsModule],
    templateUrl: './add-menu-item.component.html',
    styleUrl: './add-menu-item.component.scss'
})
export class AddMenuItemComponent {
    @Input() saving = false;
    @Output() menuItemAdded = new EventEmitter<NewDish>();
    newMenuItem: NewDish = {
        name: '', description: '', price: 0, category: '', imageUrl: '', isAvailable: true
    };

    addMenuItem() {
        const dish = this.newMenuItem;
        if (this.saving || !dish.name.trim() || !dish.category.trim() || !dish.description.trim() || !(dish.price > 0)) return;
        this.menuItemAdded.emit({...dish, name: dish.name.trim(), imageUrl: dish.imageUrl.trim()});
    }
}

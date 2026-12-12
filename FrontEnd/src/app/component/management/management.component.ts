import {Component, DestroyRef, EventEmitter, Input, OnInit, Output, inject, signal} from '@angular/core';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {DecimalPipe} from '@angular/common';
import {Observable, finalize} from 'rxjs';
import {AdminApi} from '../../Service/AdminApi';
import {EmployeeProfile, JwtService} from '../../Service/JwtService';
import {MenuItem, NewDish} from '../../class/MenuItem';
import {AddMenuItemComponent} from '../add-menu-item/add-menu-item.component';

@Component({
    selector: 'app-management',
    imports: [DecimalPipe, AddMenuItemComponent],
    templateUrl: './management.component.html',
    styles: [`
        :host { display: block; flex: 1; overflow: auto; padding: 1.5rem; }
        header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem; }
        table { border-collapse: collapse; width: 100%; }
        td, th { text-align: left; border-bottom: 1px solid #ddd; padding: .65rem; }
        button { color: #0a60bc; cursor: pointer; }
        [role="alert"] { color: #be2626; }
    `]
})
export class ManagementComponent implements OnInit {
    @Input({required: true}) section!: 'Menu' | 'Employees';
    @Output() expired = new EventEmitter<void>();
    private readonly destroyRef = inject(DestroyRef);
    private readonly api = inject(AdminApi);
    private readonly session = inject(JwtService);
    readonly busy = signal(false);
    readonly error = signal('');
    employees: EmployeeProfile[] = [];
    dishes: MenuItem[] = [];
    adding = false;

    ngOnInit() { this.reload(); }

    reload() {
        if (this.section === 'Employees') {
            this.perform(this.api.employees(), rows => this.employees = rows);
        } else {
            this.perform(this.api.dishes(), rows => this.dishes = rows);
        }
    }

    add(dish: NewDish) {
        this.perform(this.api.addDish(dish), saved => {
            this.dishes = [saved, ...this.dishes];
            this.adding = false;
        });
    }

    private perform<T>(operation: Observable<T>, apply: (result: T) => void) {
        if (this.busy()) return;
        this.busy.set(true);
        this.error.set('');
        operation.pipe(
            takeUntilDestroyed(this.destroyRef),
            finalize(() => this.busy.set(false))
        ).subscribe({
            next: apply,
            error: err => {
                if (!this.session.isTokenValid()) this.expired.emit();
                else this.error.set(err.error?.message || '操作失败，请重试');
            }
        });
    }
}

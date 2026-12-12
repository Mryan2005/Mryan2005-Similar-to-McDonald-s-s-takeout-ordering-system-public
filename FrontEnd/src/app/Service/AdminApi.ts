import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {map} from 'rxjs';
import {ADMIN_URL, EmployeeProfile, JwtService} from './JwtService';
import {MenuItem, NewDish} from '../class/MenuItem';

@Injectable({providedIn: 'root'})
export class AdminApi {
    constructor(private session: JwtService, private http: HttpClient) {}

    private list<T>(path: string) {
        return this.session.authorized(headers =>
            this.http.get<{data: T[]}>(ADMIN_URL + path, {headers})
        ).pipe(map(response => response.data));
    }

    employees() { return this.list<EmployeeProfile>('/api/employees'); }
    dishes() { return this.list<MenuItem>('/api/menu/getAll'); }

    addDish(dish: NewDish) {
        return this.session.authorized(headers =>
            this.http.post<{data: MenuItem}>(ADMIN_URL + '/api/menu/add', dish, {headers})
        ).pipe(map(response => response.data));
    }
}

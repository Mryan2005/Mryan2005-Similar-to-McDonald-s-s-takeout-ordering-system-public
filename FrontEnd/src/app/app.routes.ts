import { Routes } from '@angular/router';
import {ComponentlistComponent} from './page/componentlist/componentlist.component';
import {AppComponent} from './app.component';

export const appRoutes: Routes = [
  {
    path: 'ComponentsList',
    component: ComponentlistComponent
  },
  {
    path: '',
    component: AppComponent
  }
];

import { bootstrapApplication, BootstrapContext } from '@angular/platform-browser';
import { AppComponent } from './app/app.component';
import { appConfig } from './app/app.config';

export default function main(context: BootstrapContext) {
  return bootstrapApplication(AppComponent, appConfig, context);
}


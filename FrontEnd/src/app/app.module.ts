import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HttpClient, HTTP_INTERCEPTORS } from '@angular/common/http';
import { AppComponent } from './app.component';
import { AuthInterceptor } from './AuthInterceptor';
import { TranslateModule, TranslateLoader } from '@ngx-translate/core';
import { TranslateHttpLoader } from '@ngx-translate/http-loader';

// 这是一个工厂函数，用来告诉 ngx-translate 从哪里加载语言文件
export function HttpLoaderFactory(http: HttpClient) {
    return new TranslateHttpLoader(http, 'http://localhost:4200/assets/i18n/', '.json');
}


@NgModule({
    declarations: [
        // 移除AppComponent，因为它是独立组件
    ],
    imports: [
        BrowserModule,
        HttpClientModule,
        AppComponent, // 独立组件需要在imports中导入
        TranslateModule.forRoot({ // 配置 ngx-translate
            loader: {
                provide: TranslateLoader,
                useFactory: HttpLoaderFactory,
                deps: [HttpClient]
            }
        })
    ],
    providers: [
        { provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }
    ]
    // 移除bootstrap数组，因为独立组件需要不同的引导方式
})
export class AppModule { }

import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { JwtService } from './Service/JwtService';
import { By } from '@angular/platform-browser';
import { AddMenuItemComponent } from './component/add-menu-item/add-menu-item.component';
import { provideHttpClient } from '@angular/common/http';
import { TranslateModule } from '@ngx-translate/core';
import { TestBed } from '@angular/core/testing';
import { AppComponent } from './app.component';

describe('AppComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AppComponent, TranslateModule.forRoot()],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it(`should have the 'FrontEnd' title`, () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app.title).toEqual('FrontEnd');
  });

  it('should render the top bar', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('app-topbar')).toBeTruthy();
  });

  afterEach(() => {
    TestBed.inject(JwtService).logout();
    TestBed.inject(HttpTestingController).verify();
  });

  it('启动时不请求不存在的壁纸接口，管理员可查看员工列表，退出时关闭列表', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    app.toggleWindow('Employees');
    expect(app.windows).toEqual([]);
    app.toggleWindow('Settings');
    app.openAccount();
    app.username = 5;
    app.password = 'sample-password';
    app.login();
    app.login();
    const employee = {id: 5, name: 'Manager', admin: true, language: 'zh-CN', region: 'CN'};
    http.expectOne('http://localhost:8083/auth/employee/login')
        .flush({data: {token: 'session', expiration: 86400000, employee}});
    expect(app.page).toBe('userCenter');
    app.closeWindow('Settings');
    fixture.detectChanges();
    fixture.nativeElement.querySelector('#UserManage').click();
    fixture.detectChanges();
    const list = http.expectOne('http://localhost:8083/api/employees');
    expect(list.request.headers.get('Authorization')).toBe('Bearer session');
    list.flush({data: [employee]});
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('tbody').textContent).toContain('Manager');
    app.logout();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('tbody')).toBeNull();
    expect(fixture.nativeElement.querySelector('#UserManage')).toBeNull();
  });

  it('普通员工可以添加菜品，连续提交仅创建一次', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    const http = TestBed.inject(HttpTestingController);
    TestBed.inject(JwtService).storeToken('staff', 86400000, 7);
    fixture.detectChanges();
    http.expectOne('http://localhost:8083/auth/employee/validate-token')
        .flush({data: {UserClass: {id: 7, name: 'Staff', admin: false}}});
    app.toggleWindow('Employees');
    expect(app.windows).toEqual([]);
    app.toggleWindow('Menu');
    fixture.detectChanges();
    http.expectOne('http://localhost:8083/api/menu/getAll').flush({data: []});
    fixture.detectChanges();
    fixture.nativeElement.querySelector('app-management header button').click();
    fixture.detectChanges();
    const form = fixture.debugElement.query(By.directive(AddMenuItemComponent)).componentInstance as AddMenuItemComponent;
    Object.assign(form.newMenuItem, {name: ' 茶 ', price: 7, description: '绿茶', category: '饮料'});
    form.addMenuItem();
    form.addMenuItem();
    const post = http.expectOne('http://localhost:8083/api/menu/add');
    expect(post.request.method).toBe('POST');
    expect(post.request.body.name).toBe('茶');
    post.flush({data: {id: 31, ...post.request.body}});
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('tbody').textContent).toContain('7.00');
  });
});

import { Component, Input, TemplateRef, Output, EventEmitter, HostListener, ElementRef, OnInit, AfterViewInit, Renderer2, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
    selector: 'app-window',
    imports: [CommonModule],
    standalone: true,
    templateUrl: './window.component.html',
    styleUrl: './window.component.scss'
})
export class WindowComponent implements OnInit, AfterViewInit {

    @Input() type: 'Browser' | 'normal' | 'Columns' = 'normal';
    @Input() windowTitle!: string;
    @Input() ConnectUrl!: string;
    @Input() isSidebarVisible: boolean = true;
    @Input() dockHeight: number = 80;
    @Input() sidebarMenu: TemplateRef<any> | null = null;
    @Input() contentArea: TemplateRef<any> | null = null;
    @Input() canControlSiderbar: boolean = true;

    // 添加 Output 装饰器
    @Output() closeClicked: EventEmitter<void> = new EventEmitter<void>();
    @Output() minimizeClicked: EventEmitter<void> = new EventEmitter<void>();
    @Output() maximizeClicked: EventEmitter<boolean> = new EventEmitter<boolean>();
    @Output() sidebarToggle: EventEmitter<void> = new EventEmitter<void>();
    @Output() goBackButtom: EventEmitter<void> = new EventEmitter<void>();
    @Output() goForwardButtom: EventEmitter<void> = new EventEmitter<void>();
    @Output() dockVisibilityChange: EventEmitter<boolean> = new EventEmitter<boolean>();
    @Output() refreshClicked: EventEmitter<void> = new EventEmitter<void>();

    @ViewChild('normalFinderWindowBody', { static: false }) normalFinderWindowBody!: ElementRef;
    @ViewChild('columnsBody', { static: false }) columnsBody!: ElementRef;

    private isDragging = false;
    private startX = 0;
    private startY = 0;
    private initialX = 0;
    private initialY = 0;

    private baseZIndex = 100; // 初始 z-index 值
    private static currentZIndex = 100;
    private isMaximized: boolean = false;

    constructor(private el: ElementRef, private renderer: Renderer2) {}

    maximizedNormalFinderWindow(width: string, height: string, left: string, top: string) {
        const normalFinderWindow = this.el.nativeElement.querySelector('.normal-finder-window');
        if (normalFinderWindow) {
            this.renderer.setStyle(normalFinderWindow, 'width', width);
            this.renderer.setStyle(normalFinderWindow, 'height', height);
            this.renderer.setStyle(normalFinderWindow, 'left', left);
            this.renderer.setStyle(normalFinderWindow, 'top', top);
            this.renderer.setStyle(normalFinderWindow, 'border-radius', '0');
        }
    }

    unmaximizeNormalFinderWindow() {
        const normalFinderWindow = this.el.nativeElement.querySelector('.normal-finder-window');
        if (normalFinderWindow) {
            this.renderer.removeStyle(normalFinderWindow, 'width');
            this.renderer.removeStyle(normalFinderWindow, 'height');
            this.renderer.removeStyle(normalFinderWindow, 'left');
            this.renderer.removeStyle(normalFinderWindow, 'top');
            this.renderer.removeStyle(normalFinderWindow, 'border-radius');
        }
    }

    ngOnInit(): void {
        // 初始化操作，但不操作DOM
        WindowComponent.currentZIndex++;
    }

    ngAfterViewInit(): void {
        // DOM操作放在这里
        this.renderer.setStyle(this.el.nativeElement, 'zIndex', WindowComponent.currentZIndex.toString());
        if (this.normalFinderWindowBody) {
            const rect = this.normalFinderWindowBody.nativeElement.getBoundingClientRect();
            const windowBottomY = rect.bottom;
            // 如果底部 y 值在 dock 区域内，隐藏 dock
            if (windowBottomY >= 680) {
                this.dockVisibilityChange.emit(true); // 隐藏 dock
            } else {
                this.dockVisibilityChange.emit(false); // 显示 dock
            }
        } else if(this.columnsBody) {
            const rect = this.columnsBody.nativeElement.getBoundingClientRect();
            const windowBottomY = rect.bottom;
            // 如果底部 y 值在 dock 区域内，隐藏 dock
            if (windowBottomY >= -20) {
                this.dockVisibilityChange.emit(true); // 隐藏 dock
            } else {
                this.dockVisibilityChange.emit(false); // 显示 dock
            }
        }
    }

    @HostListener('mousedown', ['$event'])
    onMouseDown(event: MouseEvent) {
        const target = event.target as HTMLElement;

        // 检查点击的是否是 normal-title-bar
        if (target.classList.contains('normal-title-bar') || target.classList.contains('columns-content-header') || target.classList.contains('macos-controls')) {
            event.stopPropagation(); // 阻止事件冒泡
            this.isDragging = true;
            this.startX = event.clientX;
            this.startY = event.clientY;
            this.initialX = this.el.nativeElement.offsetLeft;
            this.initialY = this.el.nativeElement.offsetTop;
        }
    }

    @HostListener('document:mousemove', ['$event'])
    onMouseMove(event: MouseEvent) {
        if (this.isDragging) {
            const offsetX = event.clientX - this.startX;
            const offsetY = event.clientY - this.startY;
            const newTop = this.initialY + offsetY;

            this.el.nativeElement.style.left = (this.initialX + offsetX) + 'px';
            this.el.nativeElement.style.top = newTop + 'px';

            // 检查 normal-finder-window-body 的底部 y 值
            if (this.normalFinderWindowBody) {
                const rect = this.normalFinderWindowBody.nativeElement.getBoundingClientRect();
                const windowBottomY = rect.bottom;
                // 如果底部 y 值在 dock 区域内，隐藏 dock
                if (windowBottomY >= -20) {
                    this.dockVisibilityChange.emit(true); // 隐藏 dock
                } else {
                    this.dockVisibilityChange.emit(false); // 显示 dock
                }
            } else if(this.columnsBody) {
                const rect = this.columnsBody.nativeElement.getBoundingClientRect();
                const windowBottomY = rect.bottom;
                // 如果底部 y 值在 dock 区域内，隐藏 dock
                if (windowBottomY >= 680) {
                    this.dockVisibilityChange.emit(true); // 隐藏 dock
                } else {
                    this.dockVisibilityChange.emit(false); // 显示 dock
                }
            }
        }
    }

    @HostListener('document:mouseup', ['$event'])
    onMouseUp(event: MouseEvent) {
        this.isDragging = false;
    }

    onCloseClicked() {
        // 当关闭按钮被点击时，触发 closeClicked 事件
        this.closeClicked.emit();
    }

    onMinimizeClicked() {
        // 当最小化按钮被点击时，触发 minimizeClicked 事件
        this.minimizeClicked.emit();
    }

    onMaximizeClicked(): void {
        this.isMaximized = !this.isMaximized;

        if (this.isMaximized) {
            // 设置窗口为全屏
            this.renderer.setStyle(this.el.nativeElement, 'position', 'absolute');
            this.renderer.setStyle(this.el.nativeElement, 'top', '0');
            this.renderer.setStyle(this.el.nativeElement, 'left', '0');
            this.maximizedNormalFinderWindow('100vw', '100vh', '0', '40px');
        } else {
            // 恢复窗口为原始大小
            this.renderer.setStyle(this.el.nativeElement, 'position', 'fixed');
            this.renderer.removeStyle(this.el.nativeElement, 'width');
            this.renderer.removeStyle(this.el.nativeElement, 'height');
            this.unmaximizeNormalFinderWindow();
        }

        // 触发 maximizeClicked 事件
        this.maximizeClicked.emit(this.isMaximized);
    }

    toggleSidebar() {
        this.sidebarToggle.emit(); // 触发侧边栏切换事件
    }

    goBack() {
        this.goBackButtom.emit(); // 触发返回按钮事件
    }

    goForward() {
        this.goForwardButtom.emit(); // 触发前进按钮事件
    }

    refreshIt() {
        this.refreshClicked.emit()
    }
}

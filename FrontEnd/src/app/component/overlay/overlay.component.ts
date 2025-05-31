import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-overlay',
  imports: [],
  templateUrl: './overlay.component.html',
  styleUrl: './overlay.component.scss'
})
export class OverlayComponent {
    @Input() overlayId!: string;
    @Input() overlayTitle!: string;
    @Input() overlayMessage!: string;
    @Input() overlayIcon!: string;
    @Output() overlayClosed = new EventEmitter<void>();
}

import { Component, Input, OnInit } from '@angular/core';

@Component({
  selector: 'app-topbar',
  imports: [],
  templateUrl: './topbar.component.html',
  styleUrl: './topbar.component.scss'
})

export class TopbarComponent implements OnInit {
    currentTime: string = '';
    @Input() barTitle: string = 'Desktop';

    constructor() {
    }

    ngOnInit(): void {
        this.updateTime();
    }

    updateTime(): void {
        const now = new Date();
        this.currentTime = now.toLocaleString(undefined, {
            year: 'numeric',
            month: 'numeric',
            day: 'numeric',
            hour: 'numeric',
            minute: 'numeric',
            second: 'numeric',
        });
    }
}

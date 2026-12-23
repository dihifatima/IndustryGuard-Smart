import {Injectable} from '@angular/core';

@Injectable({providedIn: 'root'})
export class LayoutService {
    menuHidden = false;
    dark = localStorage.getItem('theme') === 'dark';

    constructor() {
        this.applyTheme();
    }

    onMenuToggle() {
        this.menuHidden = !this.menuHidden;
    }

    toggleTheme() {
        this.dark = !this.dark;
        localStorage.setItem('theme', this.dark ? 'dark' : 'light');
        this.applyTheme();
    }

    private applyTheme() {
        const link = document.getElementById('theme-css') as HTMLLinkElement | null;
        if (link) {
            link.href = `assets/layout/styles/theme/lara-${this.dark ? 'dark' : 'light'}-indigo/theme.css`;
        }
        document.documentElement.classList.toggle('app-dark', this.dark);
    }
}

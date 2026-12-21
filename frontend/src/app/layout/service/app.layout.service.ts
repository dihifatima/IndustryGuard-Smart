import {Injectable} from '@angular/core';

@Injectable({providedIn: 'root'})
export class LayoutService {
    menuHidden = false;

    onMenuToggle() {
        this.menuHidden = !this.menuHidden;
    }
}

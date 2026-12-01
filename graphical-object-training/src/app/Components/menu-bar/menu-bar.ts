import {Component, inject} from '@angular/core';
import {MenuItem} from 'primeng/api';
import {Menubar, MenubarModule} from 'primeng/menubar';
import {Avatar, AvatarModule} from 'primeng/avatar';
import {InputText, InputTextModule} from 'primeng/inputtext';
import {RippleModule} from 'primeng/ripple';
import {BadgeModule} from 'primeng/badge';
import {Menu} from 'primeng/menu';
import {AuthenticationService} from '../../Common/Services/authentication-service';

@Component({
  selector: 'NTG-menu-bar',
  imports: [AvatarModule, BadgeModule, MenubarModule, InputTextModule, RippleModule, Menu],
  templateUrl: './menu-bar.html',
  styleUrl: './menu-bar.css',
})
export class MenuBar {
  _authenticationService = inject(AuthenticationService);
  items: MenuItem[] | undefined;
  profileItems: MenuItem[] | undefined;


  ngOnInit() {
    this.items = [
      {
        label: 'Home',
        icon: 'pi pi-home',
        routerLink: "/main"
      },
      {
        label: 'Workflows',
        icon: "pi pi-share-alt",
        routerLink: "/main/workflow"
      }
    ];

    this.profileItems = [
      {
        label: "Logout",
        command: () => {
          this._authenticationService.setIsLogin(false, '');
          window.location.reload();
        }
      }
    ]
  }

}

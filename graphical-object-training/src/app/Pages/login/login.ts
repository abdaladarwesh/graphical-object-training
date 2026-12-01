import {Component, inject, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {ButtonModule} from 'primeng/button';
import {CheckboxModule} from 'primeng/checkbox';
import {InputTextModule} from 'primeng/inputtext';
import {Router} from '@angular/router';
import {AuthenticationService} from '../../Common/Services/authentication-service';
import {MessageService} from 'primeng/api';
import {ToastModule} from 'primeng/toast';

@Component({
  imports: [CommonModule, FormsModule, ButtonModule, CheckboxModule, InputTextModule, ToastModule],
  selector: 'NTG-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
  providers: [MessageService]
})
export class Login {
  private _router = inject(Router);
  private _authenticationService = inject(AuthenticationService);
  private messageService = inject(MessageService);
  email = signal<string>("");
  password = signal<string>("");
  isDisabled = signal<boolean>(false);

  handleLogin() {
    this.isDisabled.set(true);
    this._authenticationService.login(this.email(), this.password()).subscribe({
      next: (res) => {
        if (res.error == null) {
          this._authenticationService.setIsLogin(true, res.fullName);
          this._router.navigate(["/main"])
        } else {
          this.messageService.add({severity: 'error', summary: 'Error', detail: 'Login failed please try again'});
        }
        this.isDisabled.set(false);
      },
      error: () => {
        this.messageService.add({severity: 'error', summary: 'Error', detail: 'Login failed please try again'});
        this.isDisabled.set(false);
      }
    })
  }
}

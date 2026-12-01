import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';

interface LoginResponse{
  fullName: string;
  sessionId: string;
  email: string;
  error: NTGError;
}

interface NTGError{
  code: string;
  message: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthenticationService {
  private _isLogin: boolean = false;
  private _http = inject(HttpClient);
  private readonly url = "/login";
  fullName: string = '';

  constructor() {
    this._isLogin = localStorage.getItem("isLogin") == "saskdjaksjdhkasdjahskjd";
    this.fullName = localStorage.getItem('fullName');
  }

  getIsLogin(): boolean {
    return localStorage.getItem("isLogin") == "saskdjaksjdhkasdjahskjd";
  }

  login(email: string , password: string): Observable<LoginResponse>{
    return this._http.post<LoginResponse>(this.url, {
      username: email,
      password: password
    });
  }

  setIsLogin(value: boolean, fullName: string) {
    this._isLogin = value;
    this.fullName = fullName;
    localStorage.setItem("isLogin", value ? "saskdjaksjdhkasdjahskjd" : "o8ihsucschbjsdbhc");
    localStorage.setItem("fullName", fullName);
  }


}

import {CanActivateFn, Router} from '@angular/router';
import {inject} from '@angular/core';
import {AuthenticationService} from '../Services/authentication-service';

export const authenticationGuard: CanActivateFn = (route, state) => {
  const _router = inject(Router);
  const _authenticationService = inject(AuthenticationService);


  if (!_authenticationService.getIsLogin()){
    _router.navigate(['/'])
    return false;
  }
  return true;
};

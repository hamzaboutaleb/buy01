import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { tap } from 'rxjs';
import { SessionService } from '../../../core/session/session.service';
import { LoginRequest, LoginResponse } from './login.model';
import { RegisterRequest, RegisterResponse } from './register.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly session = inject(SessionService);

  register(account: RegisterRequest) {
    return this.http.post<RegisterResponse>('/auth/register', account, { timeout: 10000 });
  }

  login(credentials: LoginRequest) {
    return this.http
      .post<LoginResponse>('/auth/login', credentials, { timeout: 10000 })
      .pipe(tap(({ accessToken, expiresIn }) => this.session.start(accessToken, expiresIn)));
  }
}

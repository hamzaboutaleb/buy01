import { Injectable, signal } from '@angular/core';

const tokenKey = 'souqna-access-token';
const expiryKey = 'souqna-expires-at';

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly active = signal(false);
  private expiryTimer?: ReturnType<typeof setTimeout>;
  readonly signedIn = this.active.asReadonly();

  constructor() {
    const remaining = Number(sessionStorage.getItem(expiryKey)) - Date.now();
    if (sessionStorage.getItem(tokenKey) && remaining > 0) {
      this.scheduleExpiry(remaining);
    } else {
      this.clear();
    }
  }

  accessToken(): string | null {
    return this.signedIn() ? sessionStorage.getItem(tokenKey) : null;
  }

  start(token: string, expiresInSeconds: number): void {
    const duration = expiresInSeconds * 1000;
    sessionStorage.setItem(tokenKey, token);
    sessionStorage.setItem(expiryKey, String(Date.now() + duration));
    this.scheduleExpiry(duration);
  }

  clear(): void {
    clearTimeout(this.expiryTimer);
    sessionStorage.removeItem(tokenKey);
    sessionStorage.removeItem(expiryKey);
    this.active.set(false);
  }

  private scheduleExpiry(duration: number): void {
    clearTimeout(this.expiryTimer);
    this.active.set(true);
    this.expiryTimer = setTimeout(() => this.clear(), duration);
  }
}

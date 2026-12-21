import { Injectable, computed, signal } from '@angular/core';

export type AccountRole = 'CLIENT' | 'SELLER';

const tokenKey = 'souqna-access-token';
const expiryKey = 'souqna-expires-at';

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly token = signal<string | null>(null);
  private expiryTimer?: ReturnType<typeof setTimeout>;
  readonly accessToken = this.token.asReadonly();
  readonly signedIn = computed(() => this.token() !== null);
  /** Decides what the page shows. The API enforces the real permissions. */
  readonly role = computed(() => readRole(this.token()));

  constructor() {
    const token = sessionStorage.getItem(tokenKey);
    const remaining = Number(sessionStorage.getItem(expiryKey)) - Date.now();
    if (token && remaining > 0) {
      this.activate(token, remaining);
    } else {
      this.clear();
    }
  }

  start(token: string, expiresInSeconds: number): void {
    const duration = expiresInSeconds * 1000;
    sessionStorage.setItem(tokenKey, token);
    sessionStorage.setItem(expiryKey, String(Date.now() + duration));
    this.activate(token, duration);
  }

  clear(): void {
    clearTimeout(this.expiryTimer);
    sessionStorage.removeItem(tokenKey);
    sessionStorage.removeItem(expiryKey);
    this.token.set(null);
  }

  private activate(token: string, duration: number): void {
    clearTimeout(this.expiryTimer);
    this.token.set(token);
    this.expiryTimer = setTimeout(() => this.clear(), duration);
  }
}

function readRole(token: string | null): AccountRole | null {
  try {
    const payload = token!.split('.')[1].replaceAll('-', '+').replaceAll('_', '/');
    return JSON.parse(atob(payload)).role ?? null;
  } catch {
    return null;
  }
}

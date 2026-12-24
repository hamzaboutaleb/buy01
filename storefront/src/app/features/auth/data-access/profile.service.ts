import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Profile } from './profile.model';

@Injectable({ providedIn: 'root' })
export class ProfileService {
  private readonly http = inject(HttpClient);

  getProfile() {
    return this.http.get<Profile>('/me', { timeout: 10000 });
  }

  updateName(name: string) {
    return this.http.put<Profile>('/me', { name }, { timeout: 10000 });
  }

  updateEmail(email: string) {
    return this.http.put<Profile>('/me', { email }, { timeout: 10000 });
  }

  deleteAccount() {
    // A seller's products and images are deleted first, which can take a while.
    return this.http.delete<void>('/me', { timeout: 45000 });
  }

  removeAvatar() {
    return this.http.delete<Profile>('/me/avatar', { timeout: 10000 });
  }

  updateAvatar(file: File) {
    const body = new FormData();
    body.append('avatar', file);
    return this.http.put<Profile>('/me', body, { timeout: 30000 });
  }
}

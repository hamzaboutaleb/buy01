import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { MarketHeader } from '../../../../shared/components/market-header/market-header';
import { EmailEditor } from '../../components/email-editor/email-editor';
import { Profile } from '../../data-access/profile.model';
import { ProfileService } from '../../data-access/profile.service';

@Component({
  selector: 'app-profile-page',
  imports: [MarketHeader, EmailEditor],
  templateUrl: './profile-page.html',
  styleUrl: './profile-page.css',
})
export class ProfilePage {
  private readonly profiles = inject(ProfileService);
  private readonly destroyRef = inject(DestroyRef);
  private selectedFile?: File;

  protected readonly profile = signal<Profile | null>(null);
  protected readonly preview = signal('');
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly message = signal('');
  protected readonly imageFailed = signal(false);

  constructor() {
    this.loadProfile();
    this.destroyRef.onDestroy(() => this.discard());
  }

  protected loadProfile(): void {
    this.error.set('');
    this.profiles.getProfile().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (profile) => this.profile.set(profile),
      error: () => this.error.set('Could not load your profile.'),
    });
  }

  protected emailUpdated(email: string): void {
    this.profile.update((account) => account && { ...account, email });
  }

  protected choosePhoto(input: HTMLInputElement): void {
    const file = input.files?.[0];
    input.value = '';
    if (!file) return;

    this.discard();
    this.message.set('');
    if (!['image/jpeg', 'image/png'].includes(file.type)) {
      this.error.set('Choose a JPEG or PNG image.');
      return;
    }
    if (!file.size || file.size > 2 * 1024 * 1024) {
      this.error.set('Choose a non-empty image up to 2 MB.');
      return;
    }
    this.selectedFile = file;
    this.preview.set(URL.createObjectURL(file));
  }

  protected discard(): void {
    if (this.preview()) URL.revokeObjectURL(this.preview());
    this.preview.set('');
    this.selectedFile = undefined;
    this.error.set('');
    this.imageFailed.set(false);
  }

  protected photoUnavailable(): void {
    if (this.preview()) {
      this.discard();
      this.error.set('This image could not be opened. Choose another photo.');
    } else {
      this.imageFailed.set(true);
    }
  }

  protected savePhoto(): void {
    if (!this.selectedFile || this.saving()) return;
    this.saving.set(true);
    this.error.set('');
    this.profiles.updateAvatar(this.selectedFile).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.saving.set(false)),
    ).subscribe({
      next: ({ avatarUrl }) => {
        this.profile.update((account) => account && { ...account, avatarUrl });
        this.discard();
        this.message.set('Profile photo saved.');
      },
      error: (error: HttpErrorResponse) => this.showUploadError(error.status),
    });
  }

  private showUploadError(status: number): void {
    if (status === 403) {
      this.error.set('Only sellers can change their profile photo.');
    } else if (status === 400 || status === 413) {
      this.error.set('Choose a valid JPEG or PNG up to 2 MB and 16 megapixels.');
    } else {
      this.error.set('Could not save your photo. Please try again.');
    }
  }
}

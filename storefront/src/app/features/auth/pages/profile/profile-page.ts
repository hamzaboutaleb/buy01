import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { SessionService } from '../../../../core/session/session.service';
import { DeleteDialog } from '../../../../shared/components/delete-dialog/delete-dialog';
import { MarketHeader } from '../../../../shared/components/market-header/market-header';
import { EmailEditor } from '../../components/email-editor/email-editor';
import { NameEditor } from '../../components/name-editor/name-editor';
import { Profile } from '../../data-access/profile.model';
import { ProfileService } from '../../data-access/profile.service';

@Component({
  selector: 'app-profile-page',
  imports: [DeleteDialog, MarketHeader, EmailEditor, NameEditor],
  templateUrl: './profile-page.html',
  styleUrl: './profile-page.css',
})
export class ProfilePage {
  private readonly profiles = inject(ProfileService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly session = inject(SessionService);
  private readonly router = inject(Router);
  private readonly deleteDialog = viewChild.required(DeleteDialog);
  private selectedFile?: File;

  protected readonly profile = signal<Profile | null>(null);
  protected readonly preview = signal('');
  protected readonly removing = signal(false);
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

  protected applyChange(change: Partial<Profile>): void {
    this.profile.update((account) => account && { ...account, ...change });
  }

  protected askToDelete({ role }: Profile): void {
    this.deleteDialog().open({
      title: 'Delete your account?',
      details:
        role === 'SELLER'
          ? 'Your products and images will be deleted too. You cannot undo this.'
          : 'You cannot undo this.',
      request: this.profiles.deleteAccount(),
      success: 'Account deleted.',
      onDeleted: () => {
        this.session.clear();
        void this.router.navigateByUrl('/', { replaceUrl: true });
      },
    });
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

  protected previewRemoval(): void {
    this.error.set('');
    this.message.set('');
    this.removing.set(true);
  }

  protected discard(): void {
    this.removing.set(false);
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
    if (this.saving()) return;
    const request = this.removing()
      ? this.profiles.removeAvatar()
      : this.selectedFile && this.profiles.updateAvatar(this.selectedFile);
    if (!request) return;

    this.saving.set(true);
    this.error.set('');
    this.message.set('');
    request.pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.saving.set(false)),
    ).subscribe({
      next: ({ avatarUrl }) => {
        this.applyChange({ avatarUrl });
        this.message.set(this.removing() ? 'Profile photo removed.' : 'Profile photo saved.');
        this.discard();
      },
      error: (error: HttpErrorResponse) => this.showPhotoError(error.status),
    });
  }

  private showPhotoError(status: number): void {
    if (status === 403) return; // The interceptor already shows a notice.
    if (this.removing()) {
      this.error.set('Could not remove your photo. Please try again.');
    } else if (status === 400 || status === 413) {
      this.error.set('Choose a valid JPEG or PNG up to 2 MB and 16 megapixels.');
    } else {
      this.error.set('Could not save your photo. Please try again.');
    }
  }
}

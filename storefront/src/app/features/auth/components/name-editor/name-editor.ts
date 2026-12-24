import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ProfileService } from '../../data-access/profile.service';

@Component({
  selector: 'app-name-editor',
  imports: [ReactiveFormsModule],
  templateUrl: './name-editor.html',
  styleUrl: '../field-editor.css',
})
export class NameEditor {
  readonly name = input.required<string | null>();
  readonly updated = output<string | null>();

  private readonly profiles = inject(ProfileService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly editing = signal(false);
  protected readonly saving = signal(false);
  protected readonly saved = signal(false);
  protected readonly error = signal('');
  protected readonly fullName = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.maxLength(100)],
  });
  protected readonly form = new FormGroup({ name: this.fullName });

  protected edit(): void {
    this.fullName.reset(this.name() ?? '');
    this.saved.set(false);
    this.error.set('');
    this.editing.set(true);
  }

  protected save(): void {
    if (this.saving()) return;
    const name = this.fullName.value.trim();
    this.fullName.setValue(name);
    this.fullName.markAsTouched();
    this.error.set('');
    if (this.fullName.invalid) return;
    if (name === this.name()) {
      this.editing.set(false);
      return;
    }

    this.saving.set(true);
    this.profiles
      .updateName(name)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(false)),
      )
      .subscribe({
        next: (account) => {
          this.updated.emit(account.name);
          this.editing.set(false);
          this.saved.set(true);
        },
        error: (response: HttpErrorResponse) => this.showError(response.status),
      });
  }

  private showError(status: number): void {
    this.error.set(
      status === 400
        ? 'Enter a name up to 100 characters.'
        : 'Could not save your name. Please try again.',
    );
  }
}

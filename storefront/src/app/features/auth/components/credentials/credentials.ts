import { Component, input, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-credentials',
  imports: [ReactiveFormsModule],
  templateUrl: './credentials.html',
  styleUrl: './credentials.css',
})
export class Credentials {
  readonly nameControl = input<FormControl<string>>();
  readonly emailControl = input.required<FormControl<string>>();
  readonly passwordControl = input.required<FormControl<string>>();
  readonly registering = input(false);
  protected readonly passwordVisible = signal(false);

  protected togglePassword(): void {
    this.passwordVisible.update((visible) => !visible);
  }
}

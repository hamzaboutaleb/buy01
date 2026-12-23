import { Component, input, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-name-editor',
  imports: [ReactiveFormsModule],
  templateUrl: './name-editor.html',
  styleUrl: '../field-editor.css',
})
export class NameEditor {
  readonly name = input.required<string | null>();

  protected readonly editing = signal(false);
  protected readonly fullName = new FormControl('', { nonNullable: true });
  protected readonly form = new FormGroup({ name: this.fullName });

  protected edit(): void {
    this.fullName.reset(this.name() ?? '');
    this.editing.set(true);
  }
}

import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

@Component({
  imports: [RouterLink, RouterOutlet],
  selector: 'app-root',
  template: `
    <header class="border-bottom bg-white">
      <div class="container py-3">
        <a class="fw-bold text-dark text-decoration-none" routerLink="/">Buy 01</a>
      </div>
    </header>
    <router-outlet />
  `,
})
export class App {}

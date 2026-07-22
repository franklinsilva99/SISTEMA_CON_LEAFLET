import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink],
  template: `
    <header class="app-header">
      <h1>Sistema de Áreas Informativas</h1>
      <nav>
        <a routerLink="/publico" routerLinkActive="active">Vista pública</a>
        <a routerLink="/editor" routerLinkActive="active">Editor (admin)</a>
      </nav>
    </header>
    <main class="app-main">
      <router-outlet></router-outlet>
    </main>
  `,
  styles: [
    `
      .app-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 0.5rem 1rem;
        background: #2c3e50;
        color: white;
      }
      .app-header h1 {
        font-size: 1.1rem;
        margin: 0;
      }
      .app-header nav a {
        color: white;
        margin-left: 1rem;
        text-decoration: none;
      }
      .app-header nav a.active {
        font-weight: bold;
        text-decoration: underline;
      }
      .app-main {
        height: calc(100vh - 56px);
      }
    `,
  ],
})
export class AppComponent {}
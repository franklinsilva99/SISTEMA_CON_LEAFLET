import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'publico' },
  {
    path: 'editor',
    loadComponent: () =>
      import('./features/mapa-editor/mapa-editor.component').then(
        (m) => m.MapaEditorComponent,
      ),
  },
  {
    path: 'publico',
    loadComponent: () =>
      import('./features/mapa-publico/mapa-publico.component').then(
        (m) => m.MapaPublicoComponent,
      ),
  },
  { path: '**', redirectTo: 'publico' },
];
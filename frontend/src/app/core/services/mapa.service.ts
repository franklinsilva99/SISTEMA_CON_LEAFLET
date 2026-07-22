import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

/** DTO que viaja por la API. */
export interface AreaInformativa {
  id?: number;
  titulo: string;
  descripcion: string;
  geoJsonGeometry: string; // String GeoJSON en texto plano
}

@Injectable({ providedIn: 'root' })
export class MapaService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  publicar(area: AreaInformativa): Observable<AreaInformativa> {
    return this.http.post<AreaInformativa>(this.apiUrl, area);
  }

  obtenerTodas(): Observable<AreaInformativa[]> {
    return this.http.get<AreaInformativa[]>(this.apiUrl);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
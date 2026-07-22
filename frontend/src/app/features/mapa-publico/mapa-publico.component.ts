import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  inject,
} from '@angular/core';
import { NgIf } from '@angular/common';
import * as L from 'leaflet';
import { MapaService, AreaInformativa } from '../../core/services/mapa.service';

/**
 * Vista pública: solo lectura. Carga todas las áreas del backend
 * y las pinta con L.geoJSON.
 */
@Component({
  selector: 'app-mapa-publico',
  standalone: true,
  imports: [NgIf],
  template: `
    <div class="bar" *ngIf="areasCargadas">{{ areasCargadas }} área(s) visible(s)</div>
    <div #mapHost class="map"></div>
  `,
  styles: [
    `
      :host {
        display: block;
        height: 100%;
        position: relative;
      }
      .bar {
        position: absolute;
        top: 8px;
        right: 8px;
        z-index: 1000;
        background: rgba(255, 255, 255, 0.9);
        padding: 0.35rem 0.6rem;
        border-radius: 4px;
        font-size: 0.8rem;
      }
      .map {
        height: 100%;
      }
    `,
  ],
})
export class MapaPublicoComponent implements AfterViewInit, OnDestroy {
  @ViewChild('mapHost', { static: true }) mapHost!: ElementRef<HTMLDivElement>;
  private map!: L.Map;
  private readonly svc = inject(MapaService);

  protected areasCargadas = 0;

  ngAfterViewInit(): void {
    const el = this.mapHost.nativeElement;
    this.map = L.map(el, { center: [-12.0464, -77.0428], zoom: 13 });
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap',
    }).addTo(this.map);

    this.svc.obtenerTodas().subscribe({
      next: (areas) => this.pintarAreas(areas),
      error: () => console.error('No se pudieron cargar las áreas'),
    });
  }

  private pintarAreas(areas: AreaInformativa[]): void {
    const layer = L.geoJSON(undefined as any, {
      style: () => ({
        color: '#c0392b',
        weight: 2,
        fillColor: '#e74c3c',
        fillOpacity: 0.3,
      }),
      onEachFeature: (feature, lyr) => {
        const props = feature.properties ?? {};
        const popup = `<strong>${props.titulo ?? ''}</strong><br/>${props.descripcion ?? ''}`;
        lyr.bindPopup(popup);
      },
    });
    const geojsonFeatures: GeoJSON.Feature[] = areas.map((a) => ({
      type: 'Feature',
      properties: { titulo: a.titulo, descripcion: a.descripcion, id: a.id },
      geometry: a.geoJsonGeometry ? JSON.parse(a.geoJsonGeometry) : null,
    }));
    layer.addData(geojsonFeatures as any);
    layer.addTo(this.map);
    this.areasCargadas = areas.length;
    if (areas.length) (this.map as any).fitBounds(layer.getBounds().pad(0.1));
  }

  ngOnDestroy(): void {
    this.map?.remove();
  }
}
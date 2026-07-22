import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  viewChild,
  inject,
} from '@angular/core';
import { NgIf } from '@angular/common';
import * as L from 'leaflet';
import '@geoman-io/leaflet-geoman-free';
import { MapaService, AreaInformativa } from '../../core/services/mapa.service';
import { AreaModalComponent } from '../../shared/components/area-modal/area-modal.component';

/**
 * Vista de administración: permite dibujar polígonos, editarlos, eliminarlos
 * y publicarlos al backend. Reemplaza prompt() con un modal Angular.
 */
@Component({
  selector: 'app-mapa-editor',
  standalone: true,
  imports: [NgIf, AreaModalComponent],
  templateUrl: './mapa-editor.component.html',
  styleUrl: './mapa-editor.component.scss',
})
export class MapaEditorComponent implements AfterViewInit, OnDestroy {
  @ViewChild('mapHost', { static: true }) mapHost!: ElementRef<HTMLDivElement>;
  private readonly modal = viewChild(AreaModalComponent);

  private map!: L.Map;
  private readonly dibujados = new L.FeatureGroup();
  private readonly svc = inject(MapaService);

  mensaje = '';

  ngAfterViewInit(): void {
    const el = this.mapHost.nativeElement;
    el.style.height = '100%';
    this.map = L.map(el, { center: [-12.0464, -77.0428], zoom: 13 });
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap',
    }).addTo(this.map);
    this.dibujados.addTo(this.map);

    // Geoman: solo polígonos
    this.map.pm.addControls({
      position: 'topleft',
      drawPolygon: true,
      drawCircle: false,
      drawCircleMarker: false,
      drawMarker: false,
      drawPolyline: false,
      drawRectangle: false,
      drawText: false,
      cutPolygon: false,
      editMode: true,
      dragMode: true,
      removalMode: true,
    });

    // Captura creación
    this.map.on('pm:create', async (e: any) => {
      const layer = e.layer as L.Layer;
      this.dibujados.addLayer(layer);
      const datos = await this.modal()!.abrir();
      if (!datos) {
        this.dibujados.removeLayer(layer);
        return;
      }
      // Guardamos metadatos directamente en la capa
      (layer as any).options = { ...(layer as any).options, titulo: datos.titulo, descripcion: datos.descripcion };
      this.publicarCapa(layer);
    });

    // Captura eliminación
    this.map.on('pm:remove', (e: any) => {
      const idBBDD = e.layer?.options?.idBBDD;
      if (idBBDD) {
        this.svc.eliminar(idBBDD).subscribe({
          next: () => this.flash('Área eliminada del servidor'),
          error: () => this.flash('Error al eliminar'),
        });
      }
    });
  }

  /** Publica todas las capas que aún no tienen idBBDD. */
  publicarTodo(): void {
    const capasSinPublicar: L.Layer[] = [];
    this.dibujados.eachLayer((layer) => {
      if (!(layer as any).options?.idBBDD) capasSinPublicar.push(layer);
    });
    if (capasSinPublicar.length === 0) {
      this.flash('No hay capas nuevas por publicar');
      return;
    }
    capasSinPublicar.forEach((l) => this.publicarCapa(l));
  }

  private publicarCapa(layer: L.Layer): void {
    const geo = (layer as any).toGeoJSON() as GeoJSON.Feature;
    const opts = (layer as any).options ?? {};
    const payload: AreaInformativa = {
      titulo: opts.titulo || 'Alerta vial',
      descripcion: opts.descripcion || 'Zona restringida',
      geoJsonGeometry: JSON.stringify(geo.geometry),
    };
    this.svc.publicar(payload).subscribe({
      next: (res) => {
        (layer as any).options = { ...opts, idBBDD: res.id };
        this.flash(`Área guardada (id=${res.id})`);
      },
      error: (err) => this.flash('Error al guardar: ' + (err?.message ?? '')),
    });
  }

  private flash(msg: string): void {
    this.mensaje = msg;
    setTimeout(() => (this.mensaje = ''), 3000);
  }

  ngOnDestroy(): void {
    this.map?.remove();
  }
}
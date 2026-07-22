import { Component, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

/**
 * Modal que reemplaza al prompt() del diseño original.
 * Permite capturar título/descripción antes de publicar el área.
 * Se usa como guard de página dentro de MapaEditorComponent.
 */
@Component({
  selector: 'app-area-modal',
  standalone: true,
  imports: [NgIf, ReactiveFormsModule],
  templateUrl: './area-modal.component.html',
  styleUrl: './area-modal.component.scss',
})
export class AreaModalComponent {
  private fb = inject(FormBuilder);

  form = this.fb.group({
    titulo: ['', [Validators.required, Validators.maxLength(150)]],
    descripcion: [''],
  });

  show = false;
  private resolver?: (data: AreaModalResult | null) => void;

  abrir(): Promise<AreaModalResult | null> {
    this.form.reset({ titulo: '', descripcion: '' });
    this.show = true;
    return new Promise<AreaModalResult | null>((resolve) => {
      this.resolver = resolve;
    });
  }

  confirm(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue() as AreaModalResult;
    this.resolver?.(value);
    this.close();
  }

  cancel(): void {
    this.resolver?.(null);
    this.close();
  }

  private close(): void {
    this.show = false;
    this.resolver = undefined;
  }
}

export interface AreaModalResult {
  titulo: string;
  descripcion: string;
}
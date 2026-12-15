import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, ViewChild, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { LucideAngularModule } from 'lucide-angular';
import { finalize, forkJoin } from 'rxjs';
import { CabeceraComponent } from './cabecera';
import { BicicletaComponent } from './bicicleta';
import { Alquiler, Bicicleta } from './modelos';
import { mensajeError } from './sesion';

@Component({
  imports: [CabeceraComponent, BicicletaComponent, DatePipe, DecimalPipe, ReactiveFormsModule, LucideAngularModule],
  templateUrl: './usuario.html',
  styleUrl: './usuario.css'
})
export class UsuarioComponent {
  private http = inject(HttpClient);
  @ViewChild('reserva') reserva!: ElementRef<HTMLDialogElement>;
  @ViewChild('devolucion') devolucion!: ElementRef<HTMLDialogElement>;
  bicicletas: Bicicleta[] = [];
  alquileres: Alquiler[] = [];
  seleccion?: Bicicleta;
  pendiente?: Alquiler;
  historial = false;
  soloLibres = true;
  cargando = false;
  guardando = false;
  aviso = '';
  error = '';
  errorDialogo = '';

  form = inject(FormBuilder).nonNullable.group({
    usuarioCedula: ['', [Validators.required, Validators.pattern(/^[0-9]{10}$/)]],
    horas: [1, [Validators.required, Validators.min(1), Validators.max(12), Validators.pattern(/^[0-9]+$/)]]
  });

  constructor() {
    this.cargar();
  }

  get disponibles() {
    return this.bicicletas.filter(b => b.disponible);
  }

  get activas() {
    return this.alquileres.filter(a => a.estado === 'ACTIVO').length;
  }

  cargar() {
    this.cargando = true;
    this.error = '';
    forkJoin({
      bicicletas: this.http.get<Bicicleta[]>('/api/v1/bicicletas'),
      alquileres: this.http.get<Alquiler[]>('/api/v1/alquileres')
    }).pipe(finalize(() => this.cargando = false)).subscribe({
      next: datos => {
        this.bicicletas = datos.bicicletas;
        this.alquileres = datos.alquileres;
      },
      error: e => this.error = mensajeError(e)
    });
  }

  cambiarVista(historial: boolean) {
    this.historial = historial;
    this.aviso = '';
    this.cargar();
  }

  elegir(bici: Bicicleta) {
    this.seleccion = bici;
    this.errorDialogo = this.aviso = '';
    this.form.reset();
    this.reserva.nativeElement.showModal();
  }

  alquilar() {
    if (!this.seleccion?.disponible || this.form.invalid || this.guardando) return;
    this.guardando = true;
    const solicitud = { bicicletaId: this.seleccion.id, ...this.form.getRawValue() };
    this.http.post<Alquiler>('/api/v1/mis-alquileres', solicitud)
      .pipe(finalize(() => this.guardando = false)).subscribe({
        next: alquiler => {
          this.reserva.nativeElement.close();
          this.historial = true;
          this.aviso = 'Alquiler ' + alquiler.codigo + ' confirmado. Ya puedes usar tu bicicleta.';
          this.cargar();
        },
        error: (e: HttpErrorResponse) => {
          this.errorDialogo = mensajeError(e);
          if (e.status === 409) {
            this.cargar();
            if (e.error?.campos?.bicicletaId) this.seleccion = undefined;
          }
        }
      });
  }

  confirmarDevolucion(alquiler: Alquiler) {
    this.pendiente = alquiler;
    this.errorDialogo = this.aviso = '';
    this.devolucion.nativeElement.showModal();
  }

  devolver() {
    if (!this.pendiente || this.guardando) return;
    this.guardando = true;
    this.http.patch<Alquiler>('/api/v1/mis-alquileres/' + this.pendiente.id + '/devolver', {})
      .pipe(finalize(() => this.guardando = false)).subscribe({
        next: alquiler => {
          this.devolucion.nativeElement.close();
          this.aviso = 'Devolución registrada. El alquiler ' + alquiler.codigo + ' ha finalizado.';
          this.cargar();
        },
        error: e => {
          this.errorDialogo = mensajeError(e);
          if (e.status === 404 || e.status === 409) {
            this.pendiente = undefined;
            this.cargar();
          }
        }
      });
  }
}

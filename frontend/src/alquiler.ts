import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, ViewChild, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { LucideAngularModule } from 'lucide-angular';
import { finalize, forkJoin } from 'rxjs';
import { mensajeError } from './sesion';
import { CabeceraComponent } from './cabecera';
import { Alquiler, Bicicleta, Estado } from './modelos';

const API = '/api/v1/alquileres';

@Component({
  imports: [CabeceraComponent, DatePipe, DecimalPipe, ReactiveFormsModule, LucideAngularModule],
  templateUrl: './alquiler.html'
})
export class AlquilerComponent {
  private http = inject(HttpClient);
  @ViewChild('editor') editor!: ElementRef<HTMLDialogElement>;
  @ViewChild('confirmar') confirmar!: ElementRef<HTMLDialogElement>;

  alquileres: Alquiler[] = [];
  bicicletas: Bicicleta[] = [];
  codigos = new Map<number, string>();
  activos = 0;
  filtro = '';
  busqueda = '';
  cargando = false;
  ocupado = false;
  error = '';
  errorDialogo = '';
  aviso = '';
  editando?: number;
  porEliminar?: Alquiler;
  readonly filtros = [
    { valor: '', nombre: 'Todos' }, { valor: 'ACTIVO', nombre: 'Activos' },
    { valor: 'FINALIZADO', nombre: 'Finalizados' }
  ];

  form = inject(FormBuilder).nonNullable.group({
    codigo: ['', [Validators.required, Validators.pattern(/^ALQ-[0-9]{4}$/)]],
    usuarioCedula: ['', [Validators.required, Validators.pattern(/^[0-9]{10}$/)]],
    fechaInicio: ['', Validators.required],
    horas: [1, [Validators.required, Validators.pattern(/^[0-9]+$/), Validators.min(1), Validators.max(12)]],
    estado: ['ACTIVO' as Estado, [Validators.required, Validators.pattern(/^(ACTIVO|FINALIZADO)$/)]],
    bicicletaId: [0, [Validators.required, Validators.min(1)]]
  });

  constructor() {
    this.form.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => this.errorDialogo = '');
    this.cargar();
  }

  get visibles() {
    const texto = this.busqueda.trim().toLowerCase();
    return this.alquileres.filter(a =>
      (!this.filtro || a.estado === this.filtro) &&
      [a.codigo, a.usuarioCedula, a.modelo, this.codigos.get(a.bicicletaId)].some(
        valor => valor?.toLowerCase().includes(texto)));
  }

  cargar() {
    this.error = '';
    this.cargando = true;
    forkJoin({
      alquileres: this.http.get<Alquiler[]>(API),
      bicicletas: this.http.get<Bicicleta[]>('/api/v1/bicicletas')
    }).pipe(finalize(() => this.cargando = false)).subscribe({
      next: ({ alquileres, bicicletas }) => {
        this.alquileres = alquileres;
        this.bicicletas = bicicletas;
        this.codigos = new Map(bicicletas.map(b => [b.id, b.codigo]));
        this.activos = alquileres.filter(a => a.estado === 'ACTIVO').length;
      },
      error: e => this.error = mensajeError(e)
    });
  }

  nuevo() {
    this.editando = undefined;
    this.aviso = this.errorDialogo = '';
    const ahora = new Date();
    const local = new Date(ahora.getTime() - ahora.getTimezoneOffset() * 60000);
    this.form.reset({ fechaInicio: local.toISOString().slice(0, 16) });
    this.editor.nativeElement.showModal();
  }

  editar(id: number) {
    this.aviso = this.errorDialogo = '';
    this.ocupado = true;
    this.http.get<Alquiler>(API + '/' + id).pipe(finalize(() => this.ocupado = false)).subscribe({
      next: alquiler => {
        this.editando = id;
        this.form.reset(alquiler);
        this.editor.nativeElement.showModal();
      },
      error: e => this.error = mensajeError(e)
    });
  }

  mensaje(campo: keyof typeof this.form.controls, texto: string) {
    const control = this.form.controls[campo];
    return control.invalid && (control.dirty || control.touched) ? control.getError('servidor') || texto : '';
  }

  guardar() {
    if (this.form.invalid || this.ocupado) return;
    this.ocupado = true;
    this.errorDialogo = '';
    const datos = this.form.getRawValue();
    const peticion = this.editando
      ? this.http.put<Alquiler>(API + '/' + this.editando, datos)
      : this.http.post<Alquiler>(API, datos);
    peticion.pipe(finalize(() => this.ocupado = false)).subscribe({
      next: alquiler => {
        this.editor.nativeElement.close();
        this.aviso = 'Alquiler ' + alquiler.codigo + (this.editando ? ' actualizado.' : ' registrado.');
        this.filtro = this.busqueda = '';
        this.cargar();
      },
      error: (e: HttpErrorResponse) => {
        this.errorDialogo = mensajeError(e);
        for (const [campo, texto] of Object.entries(e.error?.campos || {})) {
          const control = this.form.get(campo);
          if (control) {
            control.setErrors({ servidor: texto });
            control.markAsTouched();
            if (texto === this.errorDialogo) this.errorDialogo = '';
          }
        }
      }
    });
  }

  pedirEliminacion(alquiler: Alquiler) {
    this.aviso = this.errorDialogo = '';
    this.porEliminar = alquiler;
    this.confirmar.nativeElement.showModal();
  }

  eliminar() {
    if (!this.porEliminar || this.ocupado) return;
    this.ocupado = true;
    const { id, codigo } = this.porEliminar;
    this.http.delete<void>(API + '/' + id).pipe(finalize(() => this.ocupado = false)).subscribe({
      next: () => {
        this.confirmar.nativeElement.close();
        this.aviso = 'Alquiler ' + codigo + ' eliminado.';
        this.cargar();
      },
      error: e => this.errorDialogo = mensajeError(e)
    });
  }
}

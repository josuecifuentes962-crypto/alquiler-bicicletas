import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { LucideAngularModule } from 'lucide-angular';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';
import { Sesion, Rol, mensajeError } from './sesion';

@Component({
  imports: [LucideAngularModule, ReactiveFormsModule, RouterLink],
  templateUrl: './login.html'
})
export class LoginComponent {
  sesion = inject(Sesion);
  perfil: Rol | undefined = inject(ActivatedRoute).snapshot.data['perfil'];
  admin = this.perfil === 'ADMIN';
  mostrar = false;
  enviando = false;
  error = '';
  form = inject(FormBuilder).nonNullable.group({
    username: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    password: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(72)]]
  });

  ingresar() {
    if (this.form.invalid || this.enviando) return;
    this.enviando = true;
    this.error = '';
    this.sesion.ingresar(this.form.getRawValue(), this.perfil).pipe(
      finalize(() => this.enviando = false)
    ).subscribe({ error: e => this.error = e instanceof HttpErrorResponse ? mensajeError(e) : e.message });
  }
}

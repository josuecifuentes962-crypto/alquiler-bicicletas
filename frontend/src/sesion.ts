import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';

export type Rol = 'ADMIN' | 'USER';

interface Acceso {
  username: string;
  role: Rol;
  token: string;
  expiresAt: string;
}

const CLAVE = 'biciquito.sesion';

@Injectable({ providedIn: 'root' })
export class Sesion {
  private http = inject(HttpClient);
  private router = inject(Router);
  private vencimiento?: number;
  actual?: Acceso;
  aviso = '';

  constructor() {
    const guardado = sessionStorage.getItem(CLAVE);
    if (!guardado) return;
    try {
      const datos: Acceso = JSON.parse(guardado);
      if (datos.token && ['ADMIN', 'USER'].includes(datos.role) && Date.parse(datos.expiresAt) > Date.now()) {
        this.iniciar(datos);
      } else {
        sessionStorage.removeItem(CLAVE);
      }
    } catch {
      sessionStorage.removeItem(CLAVE);
    }
  }

  get inicio() {
    if (!this.actual) return '/login';
    return this.actual.role === 'ADMIN' ? '/admin' : '/usuario';
  }

  ingresar(credenciales: { username: string; password: string }, perfil?: Rol) {
    this.aviso = '';
    return this.http.post<Acceso>('/api/auth/login', credenciales).pipe(
      tap(datos => {
        if (perfil && datos.role !== perfil) {
          const correcto = datos.role === 'ADMIN' ? 'Administrador' : 'Usuario';
          throw new Error('Para esta cuenta, elige el apartado ' + correcto + '.');
        }
        this.iniciar(datos);
        this.router.navigateByUrl(this.inicio);
      })
    );
  }

  private iniciar(datos: Acceso) {
    this.actual = datos;
    sessionStorage.setItem(CLAVE, JSON.stringify(datos));
    window.clearTimeout(this.vencimiento);
    this.vencimiento = window.setTimeout(() => this.salir(true), Date.parse(datos.expiresAt) - Date.now());
  }

  salir(expirada = false) {
    window.clearTimeout(this.vencimiento);
    sessionStorage.removeItem(CLAVE);
    this.actual = undefined;
    this.aviso = expirada ? 'Tu sesión venció. Vuelve a ingresar.' : '';
    this.router.navigateByUrl('/login');
  }
}

export const enviarToken: HttpInterceptorFn = (req, next) => {
  const sesion = inject(Sesion);
  const token = sesion.actual?.token;
  if (!token || !req.url.startsWith('/api/v1/')) return next(req);
  const solicitud = req.clone({ setHeaders: { Authorization: 'Bearer ' + token } });
  return next(solicitud).pipe(tap({
    error: (e: HttpErrorResponse) => {
      if (e.status === 401 && sesion.actual?.token === token) sesion.salir(true);
    }
  }));
};

export function mensajeError(e: HttpErrorResponse): string {
  if (e.error?.mensaje) return e.error.mensaje;
  return e.status ? 'No se pudo completar la operación. Inténtalo de nuevo.'
                  : 'No se pudo conectar con el servidor.';
}

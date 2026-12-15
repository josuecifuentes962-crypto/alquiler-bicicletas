import { Component, inject, importProvidersFrom } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { CanActivateFn, provideRouter, Router, RouterOutlet } from '@angular/router';
import { ArrowRight, Bike, CheckCircle2, CircleAlert, ClipboardList, Eye, EyeOff,
  LockKeyhole, LogOut, LucideAngularModule, Pencil, Plus, Search, Trash2, UserRound, X } from 'lucide-angular';
import { History, RefreshCw, ShieldCheck } from 'lucide-angular';
import { Sesion, Rol, enviarToken } from './sesion';
import { UsuarioComponent } from './usuario';
import { LoginComponent } from './login';
import { AlquilerComponent } from './alquiler';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  template: '<router-outlet />'
})
class App {}

const soloInvitados: CanActivateFn = () => {
  const sesion = inject(Sesion);
  return !sesion.actual || inject(Router).parseUrl(sesion.inicio);
};

function soloRol(rol: Rol): CanActivateFn {
  return () => {
    const sesion = inject(Sesion);
    const router = inject(Router);
    if (!sesion.actual) return router.parseUrl(rol === 'ADMIN' ? '/login/admin' : '/login/usuario');
    return sesion.actual.role === rol || router.parseUrl(sesion.inicio);
  };
}

bootstrapApplication(App, {
  providers: [
    importProvidersFrom(LucideAngularModule.pick({
      ArrowRight, Bike, CheckCircle2, CircleAlert, ClipboardList, Eye, EyeOff,
      LockKeyhole, LogOut, Pencil, Plus, Search, Trash2, UserRound, X, History, RefreshCw, ShieldCheck
    })),
    provideHttpClient(withInterceptors([enviarToken])),
    provideRouter([
      { path: 'login', component: LoginComponent, canActivate: [soloInvitados] },
      { path: 'login/usuario', component: LoginComponent, data: { perfil: 'USER' }, canActivate: [soloInvitados] },
      { path: 'login/admin', component: LoginComponent, data: { perfil: 'ADMIN' }, canActivate: [soloInvitados] },
      { path: 'usuario', component: UsuarioComponent, canActivate: [soloRol('USER')] },
      { path: 'admin', component: AlquilerComponent, canActivate: [soloRol('ADMIN')] },
      { path: 'alquileres', redirectTo: () => inject(Sesion).inicio, pathMatch: 'full' },
      { path: '**', redirectTo: 'login' }
    ])
  ]
});

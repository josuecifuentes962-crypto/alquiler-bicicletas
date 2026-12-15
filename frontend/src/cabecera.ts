import { Component, inject } from '@angular/core';
import { LucideAngularModule } from 'lucide-angular';
import { Sesion } from './sesion';

@Component({
  selector: 'app-cabecera',
  imports: [LucideAngularModule],
  template: `
    <header>
      <div class="wrap nav">
        <div class="brand"><span class="logo"><i-lucide name="bike" size="27" /></span>BiciQuito</div>
        <div class="account">
          <span class="avatar"><i-lucide [name]="admin ? 'shield-check' : 'user-round'" size="19" /></span>
          <div><strong>{{ cuenta.username }}</strong><small>{{ admin ? 'Administrador' : 'Usuario' }}</small></div>
        </div>
        <button class="secondary" (click)="sesion.salir()" aria-label="Cerrar sesión">
          <i-lucide name="log-out" size="17" /><span>Salir</span>
        </button>
      </div>
    </header>
  `
})
export class CabeceraComponent {
  sesion = inject(Sesion);
  cuenta = this.sesion.actual!;
  admin = this.cuenta.role === 'ADMIN';
}

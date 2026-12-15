import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-bicicleta',
  template: `
    <svg viewBox="0 0 284 148" aria-hidden="true" [attr.data-modelo]="modelo">
      <ellipse cx="142" cy="135" rx="112" ry="5" fill="#113e34" opacity=".12" />
      <g fill="none" stroke="#193834" stroke-linejoin="round" stroke-linecap="round">
        @for (x of [70, 214]; track x) {
          <g [attr.transform]="'translate(' + x + ' 94)'">
            @for (angle of [0, 22.5, 45, 67.5, 90, 112.5, 135, 157.5]; track angle) {
              <path d="M-35 0H35" [attr.transform]="'rotate(' + angle + ')'" stroke="#7b9690" stroke-width=".9" />
            }
            <circle r="38" [attr.stroke-width]="modelo === 'Montaña' ? 8 : 5.5" />
            <circle r="34" stroke="#ac9b73" stroke-width="2" />
          </g>
        }
        <path d="M128 96L101 26M214 94L178 17H198" stroke-width="5"/>
        <path d="M93 25Q86 20 95 20H115Q122 20 120 24L99 28Z" fill="#874828" stroke-width="2"/>
        <path d="M198 17L202 12H189" stroke-width="5"/>
        <path d="M177 17Q160 40 190 46" stroke-width="1.7"/>
        @if (modelo === 'Paseo' || modelo === 'Urbana') {
          <path d="M27 90A44 44 0 0 1 105 67M176 71A44 44 0 0 1 255 81" stroke-width="3"/>
          <path d="M32 47H97L70 94L43 47" stroke-width="2.7"/>
          <path d="M202 49L197 21H236L230 49Z" fill="#cf864b" stroke="#754830" stroke-width="2"/>
          <path d="M202 27H232M203 35H231M205 43H229" stroke="#ffd28f" stroke-width="3"/>
        }
        <path d="M70 94L110 46L128 96Z" stroke="currentColor" stroke-width="4"/>
        <path d="M108 43L128 96L194 55M188 39L200 66" stroke="currentColor" stroke-width="7"/>
        @if (modelo === 'Plegable') {
          <path d="M116 65L190 42" stroke="currentColor" stroke-width="9"/>
          <path d="M152 48L155 59" stroke-width="4"/>
        } @else if (modelo === 'Paseo' || modelo === 'Urbana') {
          <path d="M119 74Q166 67 188 39" stroke="currentColor" stroke-width="5"/>
        } @else {
          <path d="M110 46L188 39" stroke="currentColor" stroke-width="6"/>
        }
        <path d="M70 89L128 85A11 11 0 1 1 128 107L70 99A5 5 0 0 1 70 89Z" stroke-width="2"/>
        <circle cx="70" cy="94" r="3" fill="#d9decf"/>
        <circle cx="214" cy="94" r="3" fill="#d9decf"/>
        <circle cx="128" cy="96" r="10" fill="#d9decf" stroke-width="3"/>
        <path d="M120 83L136 109M131 109H142M115 83H125" stroke-width="3.5"/>
      </g>
    </svg>
  `,
  styles: `
    :host { display: block; width: 100%; }
    svg { display: block; width: 100%; height: 148px; color: #12866c; }
    [data-modelo="Montaña"] { color: #d46031; }
    [data-modelo="Híbrida"] { color: #3975be; }
    [data-modelo="Paseo"] { color: #b4780e; }
    [data-modelo="Plegable"] { color: #7955a6; }
  `
})
export class BicicletaComponent {
  @Input({ required: true }) modelo!: string;
}

export interface Bicicleta {
  id: number;
  codigo: string;
  modelo: string;
  tarifaHora: number;
  disponible: boolean;
}

export type Estado = 'ACTIVO' | 'FINALIZADO';

export interface Alquiler {
  id: number;
  codigo: string;
  usuarioCedula: string;
  fechaInicio: string;
  horas: number;
  estado: Estado;
  bicicletaId: number;
  modelo: string;
}

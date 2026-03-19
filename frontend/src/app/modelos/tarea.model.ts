export interface Tarea {
  id?: number;
  titulo: string;
  descripcion?: string;
  completada: boolean;
  creadaEn?: string;
  actualizadaEn?: string;
}

export interface RespuestaApi<T> {
  exito: boolean;
  mensaje: string;
  datos: T;
}

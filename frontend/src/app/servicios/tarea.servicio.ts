import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { Tarea, RespuestaApi } from '../modelos/tarea.model';
import { entorno } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class TareaServicio {

  private readonly urlBase = `${entorno.urlApi}/tareas`;

  constructor(private http: HttpClient) {}

  obtenerTodas(): Observable<Tarea[]> {
    return this.http.get<RespuestaApi<Tarea[]>>(this.urlBase).pipe(
      map(respuesta => respuesta.datos),
      catchError(this.manejarError)
    );
  }

  obtenerPorId(id: number): Observable<Tarea> {
    return this.http.get<RespuestaApi<Tarea>>(`${this.urlBase}/${id}`).pipe(
      map(respuesta => respuesta.datos),
      catchError(this.manejarError)
    );
  }

  crear(tarea: Tarea): Observable<Tarea> {
    return this.http.post<RespuestaApi<Tarea>>(this.urlBase, tarea).pipe(
      map(respuesta => respuesta.datos),
      catchError(this.manejarError)
    );
  }

  actualizar(id: number, tarea: Tarea): Observable<Tarea> {
    return this.http.put<RespuestaApi<Tarea>>(`${this.urlBase}/${id}`, tarea).pipe(
      map(respuesta => respuesta.datos),
      catchError(this.manejarError)
    );
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<RespuestaApi<void>>(`${this.urlBase}/${id}`).pipe(
      map(() => void 0),
      catchError(this.manejarError)
    );
  }

  private manejarError(error: HttpErrorResponse): Observable<never> {
    let mensaje = 'Ocurrió un error inesperado';
    if (error.error instanceof ErrorEvent) {
      mensaje = `Error de red: ${error.error.message}`;
    } else {
      mensaje = error.error?.mensaje || `Error del servidor: ${error.status}`;
    }
    return throwError(() => new Error(mensaje));
  }
}

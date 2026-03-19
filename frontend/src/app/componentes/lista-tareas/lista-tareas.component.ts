import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { TareaServicio } from '../../servicios/tarea.servicio';
import { Tarea } from '../../modelos/tarea.model';

@Component({
  selector: 'app-lista-tareas',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './lista-tareas.component.html',
  styleUrls: ['./lista-tareas.component.scss']
})
export class ListaTareasComponent implements OnInit {

  tareas: Tarea[] = [];
  cargando = false;
  mensajeError = '';
  mensajeExito = '';

  constructor(
    private tareaServicio: TareaServicio,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.cargarTareas();
  }

  cargarTareas(): void {
    this.cargando = true;
    this.mensajeError = '';
    this.tareaServicio.obtenerTodas().subscribe({
      next: (tareas) => {
        this.tareas = tareas;
        this.cargando = false;
      },
      error: (error) => {
        this.mensajeError = error.message;
        this.cargando = false;
      }
    });
  }

  irACrear(): void {
    this.router.navigate(['/tareas/nueva']);
  }

  irAEditar(id: number): void {
    this.router.navigate(['/tareas/editar', id]);
  }

  eliminar(id: number): void {
    if (!confirm('¿Está seguro de que desea eliminar esta tarea?')) return;
    this.tareaServicio.eliminar(id).subscribe({
      next: () => {
        this.mensajeExito = 'Tarea eliminada correctamente';
        this.cargarTareas();
        setTimeout(() => (this.mensajeExito = ''), 3000);
      },
      error: (error) => {
        this.mensajeError = error.message;
      }
    });
  }

  toggleCompletada(tarea: Tarea): void {
    const actualizada: Tarea = { ...tarea, completada: !tarea.completada };
    this.tareaServicio.actualizar(tarea.id!, actualizada).subscribe({
      next: () => {
        this.cargarTareas();
      },
      error: (error) => {
        this.mensajeError = error.message;
      }
    });
  }
}

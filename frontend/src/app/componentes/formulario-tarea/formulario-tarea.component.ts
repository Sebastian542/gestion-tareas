import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { TareaServicio } from '../../servicios/tarea.servicio';
import { Tarea } from '../../modelos/tarea.model';

@Component({
  selector: 'app-formulario-tarea',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './formulario-tarea.component.html',
  styleUrls: ['./formulario-tarea.component.scss']
})
export class FormularioTareaComponent implements OnInit {

  formulario!: FormGroup;
  modoEdicion = false;
  idTarea?: number;
  cargando = false;
  enviando = false;
  mensajeError = '';

  constructor(
    private fb: FormBuilder,
    private tareaServicio: TareaServicio,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.inicializarFormulario();
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.modoEdicion = true;
      this.idTarea = Number(id);
      this.cargarTarea(this.idTarea);
    }
  }

  inicializarFormulario(): void {
    this.formulario = this.fb.group({
      titulo: ['', [Validators.required, Validators.maxLength(100)]],
      descripcion: ['', Validators.maxLength(4000)],
      completada: [false]
    });
  }

  cargarTarea(id: number): void {
    this.cargando = true;
    this.tareaServicio.obtenerPorId(id).subscribe({
      next: (tarea) => {
        this.formulario.patchValue({
          titulo: tarea.titulo,
          descripcion: tarea.descripcion || '',
          completada: tarea.completada
        });
        this.cargando = false;
      },
      error: (error) => {
        this.mensajeError = error.message;
        this.cargando = false;
      }
    });
  }

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.enviando = true;
    this.mensajeError = '';
    const tarea: Tarea = this.formulario.value;

    const operacion = this.modoEdicion
      ? this.tareaServicio.actualizar(this.idTarea!, tarea)
      : this.tareaServicio.crear(tarea);

    operacion.subscribe({
      next: () => {
        this.router.navigate(['/tareas']);
      },
      error: (error) => {
        this.mensajeError = error.message;
        this.enviando = false;
      }
    });
  }

  cancelar(): void {
    this.router.navigate(['/tareas']);
  }

  get campoTitulo() {
    return this.formulario.get('titulo');
  }

  get campoDescripcion() {
    return this.formulario.get('descripcion');
  }
}

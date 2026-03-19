import { Routes } from '@angular/router';
import { ListaTareasComponent } from './componentes/lista-tareas/lista-tareas.component';
import { FormularioTareaComponent } from './componentes/formulario-tarea/formulario-tarea.component';

export const rutas: Routes = [
  { path: '', redirectTo: 'tareas', pathMatch: 'full' },
  { path: 'tareas', component: ListaTareasComponent },
  { path: 'tareas/nueva', component: FormularioTareaComponent },
  { path: 'tareas/editar/:id', component: FormularioTareaComponent },
  { path: '**', redirectTo: 'tareas' }
];

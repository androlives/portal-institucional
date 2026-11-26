import {Routes} from '@angular/router';
import {adminGuard} from './core/admin.guard';

export const routes: Routes = [
    {path: '', pathMatch: 'full', loadComponent: () => import('./site/public-page').then((m) => m.PublicPage)},
    {
        path: 'gestao',
        canActivate: [adminGuard],
        loadComponent: () => import('./admin/admin-shell').then((m) => m.AdminShell),
        children: [
            {path: '', pathMatch: 'full', redirectTo: 'catalogo'},
            {path: 'catalogo', loadComponent: () => import('./admin/catalogo-lista').then((m) => m.CatalogoLista)},
            {path: 'catalogo/novo', loadComponent: () => import('./admin/catalogo-form').then((m) => m.CatalogoForm)},
            {path: 'catalogo/:id', loadComponent: () => import('./admin/catalogo-form').then((m) => m.CatalogoForm)},
            {
                path: 'solicitacoes',
                loadComponent: () => import('./admin/solicitacoes-lista').then((m) => m.SolicitacoesLista)
            },
        ],
    },
    {path: '**', redirectTo: ''},
];

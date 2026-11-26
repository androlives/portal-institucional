import {HttpErrorResponse} from '@angular/common/http';
import {Component, inject, signal, viewChild} from '@angular/core';
import {Router, RouterLink} from '@angular/router';
import {AuthService} from '../core/auth.service';
import {CatalogoService} from '../core/catalogo.service';
import {Formatador} from '../core/formatador';
import {ServicoCatalogo} from '../core/models';
import {Toast} from '../core/toast.service';
import {RequestDialog} from './request-dialog';

@Component({
    selector: 'app-public-page',
    imports: [RouterLink, RequestDialog],
    templateUrl: './public-page.html',
    styleUrl: './public-page.css',
})
export class PublicPage {
    protected auth = inject(AuthService);
    protected fmt = inject(Formatador);
    protected toast = inject(Toast);
    private catalogo = inject(CatalogoService);
    private router = inject(Router);
    private dialog = viewChild.required(RequestDialog);

    protected servicos = signal<ServicoCatalogo[]>([]);
    protected estado = signal<'carregando' | 'ok' | 'erro'>('carregando');
    protected entrando = signal(false);
    protected loginErro = signal<string | null>(null);

    constructor() {

        this.catalogo.listar().subscribe({
            next: (l) => {
                this.servicos.set(l);
                this.estado.set('ok');
            },
            error: () => this.estado.set('erro'),
        });
    }

    protected abrirSolicitacao() {
        this.dialog().abrir();
    }

    protected entrar(ev: Event, senha: string) {
        ev.preventDefault();
        if (!senha) {
            this.loginErro.set('Digite a senha.');
            return;
        }
        this.entrando.set(true);
        this.loginErro.set(null);
        this.auth.login(senha).subscribe({
            next: () => {
                this.entrando.set(false);
                this.router.navigateByUrl('/gestao');
            },
            error: (e: HttpErrorResponse) => {
                this.entrando.set(false); // senha inválida mantém o modo público (AC-015)
                this.loginErro.set(this.mensagemLogin(e));
            },
        });
    }

    protected escopo(s: ServicoCatalogo) {
        return [s.descricao, s.observacaoEscopo].filter(Boolean).join(' ');
    }

    private mensagemLogin(e: HttpErrorResponse) {
        if (e.status === 401 || e.status === 403) return 'Senha inválida.';
        return e.status === 0 ? 'Backend indisponível.' : 'Não foi possível entrar agora.';
    }
}

import {Component, computed, inject} from '@angular/core';
import {RouterLink, RouterLinkActive, RouterOutlet} from '@angular/router';
import {AuthService} from '../core/auth.service';
import {SolicitacaoService} from '../core/solicitacao.service';

@Component({
    selector: 'app-admin-shell',
    imports: [RouterLink, RouterLinkActive, RouterOutlet],
    templateUrl: './admin-shell.html',
    styleUrl: './admin-shell.css',
})
export class AdminShell {
    protected auth = inject(AuthService);
    private solicitacoes = inject(SolicitacaoService);
    protected total = computed(() => this.solicitacoes.itens()?.length ?? null);

    constructor() {
        this.solicitacoes.carregar().subscribe({error: () => undefined});
    }
}

import {Component, ElementRef, computed, inject, signal, viewChild} from '@angular/core';
import {ErroHttp} from '../core/erros';
import {Formatador} from '../core/formatador';
import {Solicitacao} from '../core/models';
import {SolicitacaoService} from '../core/solicitacao.service';

@Component({
    selector: 'app-solicitacoes-lista',
    templateUrl: './solicitacoes-lista.html',
    styleUrl: './solicitacoes.css',
})
export class SolicitacoesLista {
    private api = inject(SolicitacaoService);
    private dlg = viewChild.required<ElementRef<HTMLDialogElement>>('dlg');

    protected itens = this.api.itens;
    protected erro = signal<string | null>(null);
    protected busca = signal('');
    protected confirmando = signal<string | null>(null);
    protected detalhe = signal<Solicitacao | null>(null);
    protected fmt = inject(Formatador);

    protected visiveis = computed(() => {
        const q = this.busca().trim().toLowerCase();
        return (this.itens() ?? []).filter((s) => !q || s.nome.toLowerCase().includes(q) || s.telefone.toLowerCase().includes(q));
    });

    constructor() {
        this.api.carregar().subscribe({error: (e) => this.erro.set(ErroHttp.mensagem(e, 'Não foi possível carregar as solicitações.'))});
    }

    protected resumo(s: Solicitacao) {
        const t = s.descricaoProblema ?? '';
        return t.length > 90 ? t.slice(0, 90) + '…' : t;
    }

    protected ler(s: Solicitacao) {
        this.api.obter(s.id).subscribe({
            next: (d) => {
                this.detalhe.set(d);
                this.dlg().nativeElement.showModal();
            },
            error: (e) => this.erro.set(ErroHttp.mensagem(e, 'Não foi possível abrir a solicitação.')),
        });
    }

    protected fechar() {
        this.dlg().nativeElement.close();
    }

    protected clicouFora(e: MouseEvent) {
        if (e.target === this.dlg().nativeElement) this.fechar();
    }

    protected excluir(id: string) {
        this.api.excluir(id).subscribe({
            next: () => {
                this.confirmando.set(null);
                if (this.detalhe()?.id === id) this.fechar();
            },
            error: (e) => {
                this.confirmando.set(null);
                this.erro.set(ErroHttp.mensagem(e, 'Não foi possível excluir a solicitação.'));
            },
        });
    }
}

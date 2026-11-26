import {Component, computed, inject, signal} from '@angular/core';
import {RouterLink} from '@angular/router';
import {CatalogoService} from '../core/catalogo.service';
import {ErroHttp} from '../core/erros';
import {Formatador} from '../core/formatador';
import {Categoria, ServicoCatalogo} from '../core/models';

@Component({
    selector: 'app-catalogo-lista',
    imports: [RouterLink],
    templateUrl: './catalogo-lista.html',
    styleUrl: './admin.css',
})
export class CatalogoLista {
    private api = inject(CatalogoService);
    protected fmt = inject(Formatador);
    protected itens = signal<ServicoCatalogo[]>([]);
    protected carregando = signal(true);
    protected erro = signal<string | null>(null);
    protected busca = signal('');
    protected filtro = signal<'TODOS' | Categoria>('TODOS');
    protected confirmando = signal<string | null>(null);

    protected premium = computed(() => this.itens().filter((s) => s.categoria === 'PREMIUM').length);
    protected classicos = computed(() => this.itens().filter((s) => s.categoria === 'CLASSICOS').length);
    protected visiveis = computed(() => {
        const q = this.busca().trim().toLowerCase();
        return this.itens().filter(
            (s) => (this.filtro() === 'TODOS' || s.categoria === this.filtro()) && (!q || `${s.nome} ${this.fmt.veiculo(s.veiculoReferencia)}`.toLowerCase().includes(q)),
        );
    });

    constructor() {
        this.carregar();
    }

    private carregar() {
        this.api.listar().subscribe({
            next: (l) => {
                this.itens.set(l);
                this.carregando.set(false);
            },
            error: (e) => {
                this.carregando.set(false);
                this.erro.set(ErroHttp.mensagem(e, 'Não foi possível carregar o catálogo.'));
            },
        });
    }

    protected excluir(id: string) {
        this.api.remover(id).subscribe({
            next: () => {
                this.confirmando.set(null);
                this.carregar();
            },
            error: (e) => {
                this.confirmando.set(null);
                this.erro.set(ErroHttp.mensagem(e, 'Não foi possível excluir o serviço.'));
            },
        });
    }
}

import {Component, inject, signal} from '@angular/core';
import {NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import {IMAGENS, NATUREZAS, UNIDADES} from '../core/catalogo.constantes';
import {CatalogoService} from '../core/catalogo.service';
import {ErroHttp} from '../core/erros';
import {Formatador} from '../core/formatador';
import {Categoria, ComponentePreco, Natureza, ServicoCatalogo, ServicoRequest, Unidade} from '../core/models';

@Component({
    selector: 'app-catalogo-form',
    imports: [ReactiveFormsModule, RouterLink],
    templateUrl: './catalogo-form.html',
    styleUrl: './admin.css',
})
export class CatalogoForm {
    private api = inject(CatalogoService);
    private fb = inject(NonNullableFormBuilder);
    private router = inject(Router);
    protected fmt = inject(Formatador);
    protected id = inject(ActivatedRoute).snapshot.paramMap.get('id');

    protected salvando = signal(false);
    protected erro = signal<string | null>(null);
    protected readonly imagens = IMAGENS;
    protected readonly naturezas = NATUREZAS;
    protected readonly unidades = UNIDADES;

    protected form = this.fb.group({
        nome: ['', [Validators.required, Validators.maxLength(160)]],
        categoria: ['PREMIUM' as Categoria],
        ordemExibicao: this.fb.control<number | null>(null, Validators.min(1)),
        marca: ['', [Validators.required, Validators.maxLength(80)]],
        modelo: ['', [Validators.required, Validators.maxLength(80)]],
        motorVersao: ['', Validators.maxLength(80)],
        ano: this.fb.control<number | null>(null, Validators.min(1)),
        dataReferenciaPreco: [''],
        imagemUrl: ['/assets/' + IMAGENS[0], Validators.required],
        descricao: ['', [Validators.required, Validators.maxLength(500)]],
        observacaoEscopo: ['', Validators.maxLength(500)],
        componentes: this.fb.array([this.novoComponente()]),
    });

    constructor() {
        if (!this.id) return;

        this.api.listar().subscribe({
            next: (l) => {
                const s = l.find((x) => x.id === this.id);
                if (s) this.preencher(s);
                else this.erro.set('Serviço não encontrado.');
            },
            error: (e) => this.erro.set(ErroHttp.mensagem(e, 'Não foi possível carregar o serviço.')),
        });
    }

    protected get linhas() {
        return this.form.controls.componentes;
    }

    protected adicionar() {
        this.linhas.push(this.novoComponente());
    }

    protected remover(i: number) {
        if (this.linhas.length > 1) this.linhas.removeAt(i);
    }

    // Prévia local; o total oficial é derivado pelo backend a partir dos componentes (RB-006).
    protected subtotal(v: { quantidade: number; valorUnitario: number }) {
        return Math.round((v.quantidade || 0) * (v.valorUnitario || 0) * 100) / 100;
    }

    protected total() {
        return this.linhas.controls.reduce((s, g) => s + this.subtotal(g.getRawValue()), 0);
    }

    protected salvar() {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            this.erro.set('Revise os campos obrigatórios (*), os limites de tamanho e a quantidade e o valor de cada componente.');
            return;
        }
        this.salvando.set(true);
        this.erro.set(null);
        const body = this.montarRequisicao();
        (this.id ? this.api.atualizar(this.id, body) : this.api.criar(body)).subscribe({
            next: () => this.router.navigateByUrl('/gestao/catalogo'),
            error: (e) => {
                this.salvando.set(false);
                this.erro.set(ErroHttp.mensagem(e, 'Não foi possível salvar o serviço.'));
            },
        });
    }

    private novoComponente(c?: ComponentePreco) {
        return this.fb.group({
            descricao: [c?.descricao ?? '', [Validators.required, Validators.maxLength(160)]],
            natureza: [c?.natureza ?? ('PECA_MATERIAL' as Natureza)],
            quantidade: [c?.quantidade ?? 1, [Validators.required, Validators.min(0.01)]],
            unidade: [c?.unidade ?? ('ITEM' as Unidade)],
            valorUnitario: [c?.valorUnitario ?? 0, [Validators.required, Validators.min(0)]],
        });
    }

    private preencher(s: ServicoCatalogo) {
        this.form.patchValue({
            nome: s.nome, categoria: s.categoria, ordemExibicao: s.ordemExibicao,
            marca: s.veiculoReferencia.marca, modelo: s.veiculoReferencia.modelo,
            motorVersao: s.veiculoReferencia.motorVersao ?? '', ano: s.veiculoReferencia.ano ?? null,
            dataReferenciaPreco: s.dataReferenciaPreco?.slice(0, 10) ?? '', imagemUrl: s.imagemUrl,
            descricao: s.descricao, observacaoEscopo: s.observacaoEscopo ?? '',
        });
        this.linhas.clear();
        s.componentesPreco.forEach((c) => this.linhas.push(this.novoComponente(c)));
        if (!this.linhas.length) this.linhas.push(this.novoComponente());
    }

    private montarRequisicao(): ServicoRequest {
        const v = this.form.getRawValue();
        return {
            nome: v.nome.trim(),
            categoria: v.categoria,
            ...(v.ordemExibicao != null ? {ordemExibicao: v.ordemExibicao} : {}), // vazio = backend põe ao fim do grupo
            veiculoReferencia: {
                marca: v.marca.trim(),
                modelo: v.modelo.trim(),
                motorVersao: v.motorVersao.trim() || undefined,
                ano: v.ano ?? undefined
            },
            descricao: v.descricao.trim(),
            observacaoEscopo: v.observacaoEscopo.trim() || undefined,
            imagemUrl: v.imagemUrl,
            dataReferenciaPreco: v.dataReferenciaPreco || undefined,
            componentesPreco: v.componentes.map((c) => ({
                descricao: c.descricao.trim(),
                natureza: c.natureza,
                quantidade: c.quantidade,
                unidade: c.unidade,
                valorUnitario: c.valorUnitario,
            })),
        };
    }
}

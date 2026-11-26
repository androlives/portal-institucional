import {Injectable} from '@angular/core';
import {Categoria, ComponentePreco, Endereco, VeiculoReferencia} from './models';

@Injectable({providedIn: 'root'})
export class Formatador {
    private readonly inteiro = new Intl.NumberFormat('pt-BR', {
        style: 'currency',
        currency: 'BRL',
        maximumFractionDigits: 0
    });
    private readonly centavos = new Intl.NumberFormat('pt-BR', {style: 'currency', currency: 'BRL'});
    private readonly decimal = new Intl.NumberFormat('pt-BR', {maximumFractionDigits: 2});

    private readonly altPorArquivo: Record<string, string> = {
        'servico-revisao-audi-a4.jpg': 'Mecânico verificando o motor de um Audi durante revisão',
        'servico-diagnostico-eletronico-audi-a4.jpg': 'Técnico realizando diagnóstico eletrônico em um Audi A4',
        'servico-inspecao-freios-suspensao-audi-a4.jpg': 'Mecânico inspecionando freio e suspensão de um Audi elevado',
        'servico-inspecao-fusca-1979.jpg': 'Inspeção de segurança em um Fusca clássico',
        'servico-carburador-solex-fusca.jpg': 'Mecânico revisando carburador clássico em bancada',
    };

    brl(v: number) {
        return Number.isInteger(v) ? this.inteiro.format(v) : this.centavos.format(v);
    }

    brl2(v: number) {
        return this.centavos.format(v);
    }

    pad(n: number) {
        return String(n).padStart(2, '0');
    }

    dataBr(iso: string) {
        return iso.slice(0, 10).split('-').reverse().join('/');
    }

    veiculo(v: VeiculoReferencia) {

        if (!v.motorVersao && !v.ano) return `${v.marca} · ${v.modelo}`;
        return [v.marca, v.modelo, v.motorVersao].filter(Boolean).join(' ') + (v.ano ? ` · ${v.ano}` : '');
    }

    altImagem(imagemUrl: string, nome: string) {
        return this.altPorArquivo[imagemUrl.split('/').pop() ?? ''] ?? nome;
    }

    rotuloCategoria(c: Categoria) {
        return c === 'PREMIUM' ? 'PREMIUM' : 'CLÁSSICOS';
    }

    linhaComponente(c: ComponentePreco) {
        return c.unidade === 'HORA' ? `${c.descricao} · ${this.decimal.format(c.quantidade)} h` : c.descricao;
    }

    enderecoTexto(e?: Endereco) {
        return e ? [[e.rua, e.numero].filter(Boolean).join(', '), e.complemento, e.cep].filter(Boolean).join(' · ') : '';
    }
}

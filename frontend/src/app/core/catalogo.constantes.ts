import {Natureza, Unidade} from './models';

export const NATUREZAS: { valor: Natureza; rotulo: string }[] = [
    {valor: 'PECA_MATERIAL', rotulo: 'Peça/material'},
    {valor: 'MAO_DE_OBRA', rotulo: 'Mão de obra'},
    {valor: 'OUTRO', rotulo: 'Outro'},
];

export const UNIDADES: { valor: Unidade; rotulo: string }[] = [
    {valor: 'CONJUNTO', rotulo: 'Conjunto'},
    {valor: 'ITEM', rotulo: 'Item'},
    {valor: 'HORA', rotulo: 'Hora'},
];

export const IMAGENS = [
    'servico-revisao-audi-a4.jpg',
    'servico-diagnostico-eletronico-audi-a4.jpg',
    'servico-inspecao-freios-suspensao-audi-a4.jpg',
    'servico-inspecao-fusca-1979.jpg',
    'servico-carburador-solex-fusca.jpg',
];

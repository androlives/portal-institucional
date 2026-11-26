export type Categoria = 'PREMIUM' | 'CLASSICOS';
export type Natureza = 'PECA_MATERIAL' | 'MAO_DE_OBRA' | 'OUTRO';
export type Unidade = 'CONJUNTO' | 'ITEM' | 'HORA';

export interface VeiculoReferencia {
    marca: string;
    modelo: string;
    motorVersao?: string;
    ano?: number;
}

export interface ComponentePreco {
    descricao: string;
    natureza: Natureza;
    quantidade: number;
    unidade: Unidade;
    valorUnitario: number;
    subtotal?: number;
}

export interface ServicoCatalogo {
    id: string;
    nome: string;
    categoria: Categoria;
    ordemExibicao: number;
    veiculoReferencia: VeiculoReferencia;
    descricao: string;
    observacaoEscopo?: string | null;
    imagemUrl: string;
    dataReferenciaPreco?: string | null;
    componentesPreco: ComponentePreco[];
    precoTotalReferencia: number;
    moeda: string;
}

export interface ServicoRequest {
    nome: string;
    categoria: Categoria;
    ordemExibicao?: number;
    veiculoReferencia: VeiculoReferencia;
    descricao: string;
    observacaoEscopo?: string;
    imagemUrl: string;
    dataReferenciaPreco?: string;
    componentesPreco: Omit<ComponentePreco, 'subtotal'>[];
}

export interface Endereco {
    rua?: string;
    numero?: string;
    complemento?: string;
    cep?: string;
}

export interface NovaSolicitacao {
    nome: string;
    telefone: string;
    descricaoProblema: string;
    email?: string;
    endereco?: Endereco;
}

export interface Solicitacao extends NovaSolicitacao {
    id: string;
}

export interface LoginRequest {
    senha: string;
}

export interface TokenResponse {
    token: string;
}

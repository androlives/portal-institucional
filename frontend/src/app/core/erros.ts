import {HttpErrorResponse} from '@angular/common/http';

export class ErroHttp {

    static mensagem(e: unknown, padrao: string): string {
        switch ((e as HttpErrorResponse)?.status) {
            case 0:
                return 'Backend indisponível. Verifique se os serviços estão em execução.';
            case 401:
                return 'Sessão encerrada. Entre novamente.';
            case 403:
                return 'Sem permissão para esta operação (requer perfil ADMIN).';
            case 400:
            case 422:
                return 'Dados inválidos. Revise os campos e tente novamente.';
            case 404:
                return 'Registro não encontrado.';
            default:
                return padrao;
        }
    }
}

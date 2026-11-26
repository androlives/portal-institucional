import {HttpClient} from '@angular/common/http';
import {Injectable, inject, signal} from '@angular/core';
import {tap} from 'rxjs';
import {API} from './api.config';
import {NovaSolicitacao, Solicitacao} from './models';

@Injectable({providedIn: 'root'})
export class SolicitacaoService {
    private http = inject(HttpClient);
    readonly itens = signal<Solicitacao[] | null>(null);

    enviar(s: NovaSolicitacao) {
        return this.http.post<unknown>(API.solicitacoes, s);
    }

    carregar() {
        return this.http.get<Solicitacao[]>(API.adminSolicitacoes).pipe(tap((l) => this.itens.set(l)));
    }

    obter(id: string) {
        return this.http.get<Solicitacao>(`${API.adminSolicitacoes}/${id}`);
    }

    excluir(id: string) {
        return this.http.delete<void>(`${API.adminSolicitacoes}/${id}`).pipe(
            tap(() => this.itens.update((l) => (l ? l.filter((x) => x.id !== id) : l))),
        );
    }
}

import {HttpClient} from '@angular/common/http';
import {Injectable, inject} from '@angular/core';
import {API} from './api.config';
import {ServicoCatalogo, ServicoRequest} from './models';

@Injectable({providedIn: 'root'})
export class CatalogoService {
    private http = inject(HttpClient);

    listar() {
        return this.http.get<ServicoCatalogo[]>(API.servicos);
    }

    criar(b: ServicoRequest) {
        return this.http.post<ServicoCatalogo>(API.servicos, b);
    }

    atualizar(id: string, b: ServicoRequest) {
        return this.http.put<ServicoCatalogo>(`${API.servicos}/${id}`, b);
    }

    remover(id: string) {
        return this.http.delete<void>(`${API.servicos}/${id}`);
    }
}

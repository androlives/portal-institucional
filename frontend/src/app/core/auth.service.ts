import {HttpClient} from '@angular/common/http';
import {Injectable, computed, inject, signal} from '@angular/core';
import {Router} from '@angular/router';
import {tap} from 'rxjs';
import {API} from './api.config';
import {LoginRequest, TokenResponse} from './models';
import {Toast} from './toast.service';

@Injectable({providedIn: 'root'})
export class AuthService {
    private http = inject(HttpClient);
    private router = inject(Router);
    private toast = inject(Toast);
    private readonly chave = 'oficina.token';
    private _token = signal<string | null>(this.lerValido());
    private timer?: ReturnType<typeof setTimeout>;

    readonly logado = computed(() => this._token() !== null);

    constructor() {
        const token = this._token();
        if (token) this.agendar(token);
    }

    get token() {
        return this._token();
    }

    login(senha: string) {
        const body: LoginRequest = {senha};
        return this.http.post<TokenResponse>(API.login, body).pipe(tap((r) => this.iniciar(r.token)));
    }

    sair(aviso?: string) {
        clearTimeout(this.timer);
        this.armazenar(null);
        this._token.set(null);
        if (aviso) this.toast.mostrar(aviso);
        this.router.navigateByUrl('/');
    }

    private iniciar(token: string) {
        this.armazenar(token);
        this._token.set(token);
        this.agendar(token);
    }

    private armazenar(token: string | null) {
        try {
            if (token) sessionStorage.setItem(this.chave, token);
            else sessionStorage.removeItem(this.chave);
        } catch {
        }
    }

    private lerValido(): string | null {
        try {
            const token = sessionStorage.getItem(this.chave);
            if (token && this.expiraEm(token) > Date.now()) return token;
            if (token) sessionStorage.removeItem(this.chave);
        } catch {
        }
        return null;
    }

    private expiraEm(token: string): number {
        try {
            const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
            return typeof payload.exp === 'number' ? payload.exp * 1000 : Number.POSITIVE_INFINITY;
        } catch {
            return Number.POSITIVE_INFINITY;
        }
    }

    private agendar(token: string) {
        clearTimeout(this.timer);
        const ms = this.expiraEm(token) - Date.now();
        if (Number.isFinite(ms)) this.timer = setTimeout(() => this.sair('Sessão encerrada. Entre novamente para continuar.'), Math.max(ms, 0));
    }
}

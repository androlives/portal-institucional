import {Injectable, signal} from '@angular/core';

@Injectable({providedIn: 'root'})
export class Toast {
    readonly mensagem = signal<string | null>(null);
    private timer?: ReturnType<typeof setTimeout>;

    mostrar(msg: string) {
        this.mensagem.set(msg);
        clearTimeout(this.timer);
        this.timer = setTimeout(() => this.mensagem.set(null), 4500);
    }
}

import {Component, ElementRef, inject, signal, viewChild} from '@angular/core';
import {NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {ErroHttp} from '../core/erros';
import {Endereco, NovaSolicitacao} from '../core/models';
import {SolicitacaoService} from '../core/solicitacao.service';
import {Toast} from '../core/toast.service';

@Component({
    selector: 'app-request-dialog',
    imports: [ReactiveFormsModule],
    templateUrl: './request-dialog.html',
    styleUrl: './request-dialog.css',
})
export class RequestDialog {
    private api = inject(SolicitacaoService);
    private fb = inject(NonNullableFormBuilder);
    private toast = inject(Toast);
    private dlg = viewChild.required<ElementRef<HTMLDialogElement>>('dlg');

    protected enviando = signal(false);
    protected erro = signal<string | null>(null);
    protected form = this.fb.group({
        nome: ['', [Validators.required, Validators.maxLength(120)]],
        telefone: ['', [Validators.required, Validators.pattern(/^[0-9()+\-.\s]{8,20}$/)]],
        email: ['', [Validators.email, Validators.maxLength(120)]],
        rua: ['', Validators.maxLength(160)],
        numero: ['', Validators.maxLength(20)],
        complemento: ['', Validators.maxLength(80)],
        cep: ['', Validators.pattern(/^([0-9]{5}-?[0-9]{3})?$/)],
        descricaoProblema: ['', [Validators.required, Validators.maxLength(500)]],
    });

    abrir() {
        this.erro.set(null);
        this.dlg().nativeElement.showModal();
    }

    protected fechar() {
        this.dlg().nativeElement.close();
    }

    protected clicouFora(e: MouseEvent) {
        if (e.target === this.dlg().nativeElement) this.fechar();
    }

    protected enviar() {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            this.erro.set('Informe nome, telefone válido e a descrição do problema (até 500 caracteres). E-mail e CEP, se preenchidos, precisam estar em formato válido.');
            return;
        }
        this.enviando.set(true);
        this.erro.set(null);
        this.api.enviar(this.montarSolicitacao()).subscribe({
            next: () => {
                this.enviando.set(false);
                this.form.reset();
                this.fechar();
                this.toast.mostrar('Solicitação enviada com sucesso. Ela não é um agendamento; o contato é feito fora do site.');
            },
            error: (e) => {
                this.enviando.set(false);
                this.erro.set(ErroHttp.mensagem(e, 'Não foi possível enviar agora. Seus dados foram mantidos; tente novamente.'));
            },
        });
    }

    private montarSolicitacao(): NovaSolicitacao {
        const v = this.form.getRawValue();
        const t = (s: string) => s.trim();
        const endereco = Object.fromEntries(
            Object.entries({
                rua: t(v.rua),
                numero: t(v.numero),
                complemento: t(v.complemento),
                cep: t(v.cep)
            }).filter(([, x]) => x),
        ) as Endereco;
        return {
            nome: t(v.nome), telefone: t(v.telefone), descricaoProblema: t(v.descricaoProblema),
            ...(t(v.email) ? {email: t(v.email)} : {}),
            ...(Object.keys(endereco).length ? {endereco} : {}),
        };
    }
}

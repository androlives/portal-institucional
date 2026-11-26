import {HttpErrorResponse, HttpInterceptorFn} from '@angular/common/http';
import {inject} from '@angular/core';
import {catchError, throwError} from 'rxjs';
import {API} from './api.config';
import {AuthService} from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
    const auth = inject(AuthService);
    const token = auth.token;
    const protegida = !!token && req.url.startsWith('/api/') && req.url !== API.login;
    const alvo = protegida ? req.clone({setHeaders: {Authorization: `Bearer ${token}`}}) : req;
    return next(alvo).pipe(
        catchError((e: HttpErrorResponse) => {
            if (e.status === 401 && protegida) auth.sair('Sua sessão expirou. Entre novamente para continuar.');
            return throwError(() => e);
        }),
    );
};

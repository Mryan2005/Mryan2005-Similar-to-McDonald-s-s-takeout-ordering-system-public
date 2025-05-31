import { HttpClient, HttpContext, HttpHeaders, HttpParams } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable, of, forkJoin } from "rxjs";
import { map, catchError, switchMap } from "rxjs/operators";

@Injectable({
    providedIn: 'root'
})

export class CharacterService {

    constructor(private http: HttpClient) {
    }

    searchResults: any;

    public searchChara(url: string, ch:string | undefined = '', body: any | undefined, hasBody: boolean = false, options: {
        headers?: HttpHeaders | Record<string, string | string[]>;
        context?: HttpContext;
        observe?: 'body';
        params?: HttpParams | Record<string, string | number | boolean | ReadonlyArray<string | number | boolean>>;
        reportProgress?: boolean;
        responseType: 'arraybuffer';
        withCredentials?: boolean;
        transferCache?: {
            includeHeaders?: string[];
        } | boolean;
    }): Observable<any[]> {
        if (!hasBody) {
            return this.http.get(url + ch, options).pipe(
                map((response: any) => {
                    if (response.code == 200) {
                        return response.data || [];
                    }
                    return [];
                }),
                catchError(error => {
                    console.error('搜索失败:', error);
                    return of([]);
                })
            );
        } else {
            return this.http.post(url, body).pipe(
                switchMap((response: any) => {
                    if (response.code == 0) {
                        return this.http.get('http://localhost:8080/character/getByKeyword?keyword=' + response.data, options).pipe(
                            map((response1: any) => {
                                if (response1.code === 200) {
                                    return response1.data || [];
                                }
                                return [];
                            })
                        );
                    }
                    return of([]);
                }),
                catchError(error => {
                    console.error('搜索失败:', error);
                    return of([]);
                })
            );
        }
    }
}

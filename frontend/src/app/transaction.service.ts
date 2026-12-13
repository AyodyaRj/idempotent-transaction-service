import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
export interface TransactionRequest {requestId:string;transactionId:string;accountId:string;amount:number;sequence:number;}
export interface TransactionRecord extends TransactionRequest {status:'PENDING'|'PROCESSING'|'COMPLETED'|'FAILED';attempts:number;lastError:string|null;createdAt:string;updatedAt:string;duplicate:boolean;}
export interface Metrics {pending:number;processing:number;completed:number;failed:number;}
@Injectable({providedIn:'root'}) export class TransactionService {
 private http=inject(HttpClient);
 list():Observable<TransactionRecord[]>{return this.http.get<TransactionRecord[]>('/api/transactions');}
 submit(d:TransactionRequest):Observable<TransactionRecord>{return this.http.post<TransactionRecord>('/api/transactions',d);}
 retry(id:string):Observable<TransactionRecord>{return this.http.post<TransactionRecord>(`/api/transactions/${encodeURIComponent(id)}/retry`,{});}
 metrics():Observable<Metrics>{return this.http.get<Metrics>('/api/transactions/metrics');}
 analyze(context:string):Observable<{source:string;analysis:string}>{return this.http.post<{source:string;analysis:string}>('/api/ai/analyze',{context});}
}
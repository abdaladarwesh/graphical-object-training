import {inject, Injectable} from '@angular/core';
import {HttpClient, httpResource} from '@angular/common/http';
import {Observable} from 'rxjs';


@Injectable({
  providedIn: 'root',
})
export class WorkflowService {
  private readonly url = "/api/v1/workflows";
  private http = inject(HttpClient);

  workflowsResource = httpResource<WorkflowInfo[]>(() => this.url);

  getWorkflowById(id: number): Observable<WorkflowInfo> {
    return this.http.get<WorkflowInfo>(`${this.url}/${id}`);
  }

  createNewWorkflow(workflow: Partial<WorkflowInfo> = {}): Observable<WorkflowInfo> {
    return this.http.post<WorkflowInfo>(this.url, workflow);
  }

  updateWorkflow(id: number, workflow: Partial<WorkflowInfo>): Observable<WorkflowInfo> {
    return this.http.put<WorkflowInfo>(`${this.url}/${id}`, workflow);
  }

  clearWorkflow(id: number): Observable<WorkflowInfo> {
    return this.http.delete<WorkflowInfo>(`${this.url}/${id}/clear`);
  }

  deleteWorkflow(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

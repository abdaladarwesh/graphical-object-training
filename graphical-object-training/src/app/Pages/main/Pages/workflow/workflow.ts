import {Component, inject, OnInit, signal} from '@angular/core';
import {WorkflowService} from '../../../../Common/Services/workflow-service';
import {TableModule} from 'primeng/table';
import {MessageService} from 'primeng/api';
import {ToastModule} from 'primeng/toast';
import {Router} from '@angular/router';
import {ButtonModule} from 'primeng/button';
import {DialogModule} from 'primeng/dialog';
import {InputTextModule} from 'primeng/inputtext';
import {FormsModule} from '@angular/forms';
import {ProgressSpinnerModule} from 'primeng/progressspinner';

@Component({
  selector: 'app-workflow',
  imports: [
    TableModule,
    ToastModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    FormsModule,
    ProgressSpinnerModule
  ],
  templateUrl: './workflow.html',
  styleUrl: './workflow.css',
  providers: [MessageService]

})
export class Workflow implements OnInit {

  private messageService = inject(MessageService);
  private workflowService = inject(WorkflowService);
  private router = inject(Router);
  isLoading = this.workflowService.workflowsResource.isLoading;
  workflows = this.workflowService.workflowsResource.value;
  error = this.workflowService.workflowsResource.error;

  isCreateDialogVisible = signal<boolean>(false);
  newWorkflowName = signal<string>('');
  isCreating = signal<boolean>(false);
  deletingId = signal<number | null>(null);
  openingId = signal<number | null>(null);

  ngOnInit(): void {
    this.workflowService.workflowsResource.reload();
  }

  openCreateDialog() {
    this.newWorkflowName.set('');
    this.isCreateDialogVisible.set(true);
  }

  createWorkflow() {
    if (this.isCreating()) {
      return;
    }
    const name = this.newWorkflowName().trim() || 'Workflow';
    this.isCreating.set(true);
    this.workflowService.createNewWorkflow({ name }).subscribe({
      next: (workflow) => {
        this.isCreating.set(false);
        this.isCreateDialogVisible.set(false);
        this.router.navigate(["/main/process", workflow.id]);
      },
      error: () => {
        this.isCreating.set(false);
        this.messageService.add({severity: 'error', summary: 'Error', detail: 'An error occurred while creating workflow'});
      }
    });
  }

  openWorkflow(id: number) {
    this.openingId.set(id);
    this.router.navigate(["/main/process", id]);
  }

  deleteWorkflow(id: number) {
    if (this.deletingId() !== null) {
      return;
    }
    this.deletingId.set(id);
    this.workflowService.deleteWorkflow(id).subscribe({
      next: () => {
        this.deletingId.set(null);
        this.workflowService.workflowsResource.reload();
        this.messageService.add({severity: 'success', summary: 'Deleted', detail: 'Workflow deleted successfully'});
      },
      error: () => {
        this.deletingId.set(null);
        this.messageService.add({severity: 'error', summary: 'Error', detail: 'An error occurred while deleting workflow'});
      }
    });
  }

}

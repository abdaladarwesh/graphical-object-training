import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { SplitterModule } from 'primeng/splitter';
import { Shape } from './shape/shape';
import { v4 as uuid } from 'uuid';
import { Menu, MenuModule } from 'primeng/menu';
import { ButtonModule } from 'primeng/button';
import { MenuItem, MessageService } from 'primeng/api';
import { FormsModule } from '@angular/forms';
import { ColorPickerModule } from 'primeng/colorpicker';
import { SliderModule } from 'primeng/slider';
import { InputNumberModule } from 'primeng/inputnumber';
import { InputTextModule } from 'primeng/inputtext';
import { DialogModule } from 'primeng/dialog';
import { ToastModule } from 'primeng/toast';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { WorkflowService } from '../../../../Common/Services/workflow-service';
import { Observable, Subject } from 'rxjs';

@Component({
  selector: 'app-process',
  imports: [
    SplitterModule,
    Shape,
    MenuModule,
    ButtonModule,
    FormsModule,
    ColorPickerModule,
    SliderModule,
    InputNumberModule,
    InputTextModule,
    DialogModule,
    ToastModule,
    ProgressSpinnerModule,
  ],
  templateUrl: './process.html',
  styleUrl: './process.css',
  providers: [MessageService],
})
export class Process implements OnInit {
  private workflowService = inject(WorkflowService);
  private messageService = inject(MessageService);

  workflowName = signal<string>('Workflow');
  displayedShapes = signal<ShapeInfo[]>([]);
  availableShapes = signal<ShapeInfo[]>([]);
  displayedLines = signal<LineInfo[]>([]);
  selectedShapeIndex = signal<number | null>(null);
  isCircleSelected = signal<boolean>(false);
  lastSelectedMouseX = signal<number | null>(null);
  lastSelectedMouseY = signal<number | null>(null);
  selectedShapeIndexForDrag = signal<number | null>(null);
  lastSelectedCirclePositionX = signal<number | null>(null);
  lastSelectedCirclePositionY = signal<number | null>(null);
  activeLine = signal<{ startX: number; endY: number; endX: number; startY: number } | null>(null);
  hoveredCircleShapeIndex = signal<number | null>(null);
  selectedLineId = signal<string | null>(null);
  selectedShapeForEditId = signal<string | null>(null);
  selectedShapeForEdit = computed(
    () => this.displayedShapes().find((s) => s.id === this.selectedShapeForEditId()) ?? null
  );

  idParam = input.required<string>({ alias: 'id' });
  workflowId = computed(() => Number(this.idParam()));

  savedSnapshot = signal<string>('');
  isLoading = signal<boolean>(false);
  isSaving = signal<boolean>(false);
  isExitDialogVisible = signal<boolean>(false);
  private exitSubject: Subject<boolean> | null = null;
  private exitDecisionMade = false;

  hasUnsavedChanges = computed(() => {
    if (!this.savedSnapshot()) {
      return false;
    }
    const current = this.createSnapshot(
      this.workflowName(),
      this.displayedShapes(),
      this.displayedLines()
    );
    return current !== this.savedSnapshot();
  });

  items: MenuItem[] = [
    {
      label: 'Delete',
      icon: 'pi pi-trash text-red',
      command: () => {
        this.displayedLines.update((lines) => {
          return lines.filter((lin) => lin.id !== this.selectedLineId());
        });
        this.selectedLineId.set(null);
      },
    },
  ];

  ngOnInit(): void {
    this.availableShapes.set([
      {
        id: '',
        text: 'Shape',
        strokeColor: '#5e5e5e',
        borderRadius: 20,
        strokeWidth: 1,
        color: 'white',
        width: 200,
        height: 100,
        x: 0,
        y: 0,
      },
    ]);

    this.loadWorkflow();
  }

  private loadWorkflow() {
    this.isLoading.set(true);
    this.workflowService.getWorkflowById(this.workflowId()).subscribe({
      next: (workflow) => {
        const name = workflow.name ?? 'Workflow';
        const shapes = workflow.shapes ?? [];
        const lines = workflow.lines ?? [];
        this.workflowName.set(name);
        this.displayedShapes.set(shapes);
        this.displayedLines.set(lines);
        this.savedSnapshot.set(this.createSnapshot(name, shapes, lines));
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load workflow',
        });
      },
    });
  }

  private createSnapshot(name: string, shapes: ShapeInfo[], lines: LineInfo[]): string {
    return JSON.stringify({
      name,
      shapes: shapes.map((s) => ({
        id: s.id,
        width: s.width,
        height: s.height,
        color: s.color,
        strokeWidth: s.strokeWidth,
        strokeColor: s.strokeColor,
        borderRadius: s.borderRadius,
        text: s.text,
        x: s.x,
        y: s.y,
      })),
      lines: lines.map((l) => ({
        startShapeId: l.startShapeId,
        endShapeId: l.endShapeId,
      })),
    });
  }

  protected onShapePropertyChange(shape: ShapeInfo) {
    this.displayedShapes.update((shapes) =>
      shapes.map((s) => (s.id === shape.id ? { ...shape } : s))
    );
  }

  protected saveWorkflow() {
    this.isSaving.set(true);
    const payload: WorkflowInfo = {
      id: this.workflowId(),
      name: this.workflowName(),
      shapes: this.displayedShapes(),
      lines: this.displayedLines(),
    };

    this.workflowService.updateWorkflow(this.workflowId(), payload).subscribe({
      next: (saved) => {
        const name = saved.name ?? this.workflowName();
        const shapes = saved.shapes ?? [];
        const lines = saved.lines ?? [];
        this.workflowName.set(name);
        this.displayedShapes.set(shapes);
        this.displayedLines.set(lines);
        this.savedSnapshot.set(this.createSnapshot(name, shapes, lines));
        this.isSaving.set(false);
        this.messageService.add({
          severity: 'success',
          summary: 'Saved',
          detail: 'Workflow saved successfully',
        });
      },
      error: () => {
        this.isSaving.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to save workflow',
        });
      },
    });
  }

  canDeactivate(): Observable<boolean> | boolean {
    if (!this.hasUnsavedChanges()) {
      return true;
    }
    this.exitDecisionMade = false;
    this.exitSubject = new Subject<boolean>();
    this.isExitDialogVisible.set(true);
    return this.exitSubject.asObservable();
  }

  protected confirmSaveAndExit() {
    this.isSaving.set(true);
    const payload: WorkflowInfo = {
      id: this.workflowId(),
      name: this.workflowName(),
      shapes: this.displayedShapes(),
      lines: this.displayedLines(),
    };

    this.workflowService.updateWorkflow(this.workflowId(), payload).subscribe({
      next: (saved) => {
        const name = saved.name ?? this.workflowName();
        const shapes = saved.shapes ?? [];
        const lines = saved.lines ?? [];
        this.workflowName.set(name);
        this.displayedShapes.set(shapes);
        this.displayedLines.set(lines);
        this.savedSnapshot.set(this.createSnapshot(name, shapes, lines));
        this.isSaving.set(false);
        this.exitDecisionMade = true;
        this.isExitDialogVisible.set(false);
        this.exitSubject?.next(true);
        this.exitSubject?.complete();
        this.exitSubject = null;
      },
      error: () => {
        this.isSaving.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to save workflow',
        });
      },
    });
  }

  protected confirmDiscardAndExit() {
    this.exitDecisionMade = true;
    this.isExitDialogVisible.set(false);
    this.exitSubject?.next(true);
    this.exitSubject?.complete();
    this.exitSubject = null;
  }

  protected onExitDialogHide() {
    if (!this.exitDecisionMade && this.exitSubject) {
      this.exitSubject.next(false);
      this.exitSubject.complete();
      this.exitSubject = null;
    }
  }

  protected handleMouseDown(e: MouseEvent, index: number) {
    e.preventDefault();
    this.selectedShapeIndex.set(index);
    this.lastSelectedMouseX.set(e.x);
    this.lastSelectedMouseY.set(e.y);
  }

  private moveShape(e: MouseEvent) {
    let dx = e.x - this.lastSelectedMouseX();
    let dy = e.y - this.lastSelectedMouseY();

    this.displayedShapes.update((shapes) => {
      return shapes.map((shape, i) => {
        if (i == this.selectedShapeIndex()) {
          return {
            ...shape,
            x: shape.x + dx,
            y: shape.y + dy,
          };
        }
        return shape;
      });
    });
  }

  private moveActiveLine(e: MouseEvent, drawingArea: HTMLDivElement) {
    let rect = drawingArea.getBoundingClientRect();
    let line = {
      startX: this.lastSelectedCirclePositionX() - rect.x,
      startY: this.lastSelectedCirclePositionY() - rect.y,
      endX: e.x - rect.x,
      endY: e.y - rect.y,
    };
    this.activeLine.set(line);
  }

  protected handleMouseMove(e: MouseEvent, drawingArea: HTMLDivElement) {
    e.preventDefault();
    if (this.selectedShapeIndex() != null && !this.isCircleSelected()) {
      this.moveShape(e);
    } else if (this.selectedShapeIndex() !== null && this.isCircleSelected()) {
      this.moveActiveLine(e, drawingArea);
    }
    this.lastSelectedMouseY.set(e.y);
    this.lastSelectedMouseX.set(e.x);
  }

  protected handleDrop(e: DragEvent, drawingArea: HTMLDivElement) {
    e.preventDefault();
    let rect = drawingArea.getBoundingClientRect();
    if (this.selectedShapeIndexForDrag() !== null) {
      let shape = this.availableShapes().at(this.selectedShapeIndexForDrag());
      let newShape: ShapeInfo = {
        ...shape,
        id: uuid(),
        x: e.x - rect.x,
        y: e.y - rect.y,
      };
      this.displayedShapes.update((shapes) => {
        return [...shapes, newShape];
      });
    }
  }

  protected clearDisplayedShapes() {
    this.displayedShapes.set([]);
    this.displayedLines.set([]);
    this.selectedShapeForEditId.set(null);
  }

  protected handleCircleClick(e: MouseEvent) {
    this.isCircleSelected.set(true);
    this.lastSelectedCirclePositionX.set(e.x);
    this.lastSelectedCirclePositionY.set(e.y);
  }

  protected handleMouseUp() {
    if (this.activeLine() != null && this.hoveredCircleShapeIndex() != null) {
      let startShape = this.displayedShapes().at(this.selectedShapeIndex());
      let endShape = this.displayedShapes().at(this.hoveredCircleShapeIndex());
      if (startShape && endShape && startShape.id !== endShape.id) {
        let line: LineInfo = {
          id: uuid(),
          startShapeId: startShape.id,
          endShapeId: endShape.id,
        };
        const alreadyExists = this.displayedLines().some(
          (l) => l.startShapeId === line.startShapeId && l.endShapeId === line.endShapeId
        );
        if (!alreadyExists) {
          this.displayedLines.update((lines) => [...lines, line]);
        }
      }
    }
    this.selectedShapeIndex.set(null);
    this.isCircleSelected.set(false);
    this.activeLine.set(null);
  }

  getDisplayedLineCoordinates(lineInfo: LineInfo) {
    let startShape = this.displayedShapes().find((shape) => shape.id === lineInfo.startShapeId);
    let endShape = this.displayedShapes().find((shape) => shape.id === lineInfo.endShapeId);
    if (!startShape || !endShape) {
      return { startX: 0, startY: 0, endX: 0, endY: 0 };
    }

    const startCenterX = startShape.x + startShape.width / 2 + 6;
    const startCenterY = startShape.y + startShape.height + 6;

    const endCenterX = endShape.x + endShape.width / 2 + 6;
    const endCenterY = endShape.y + 6;


    const midX = startCenterY + (endCenterY - startCenterY) / 2;

    let d: string = `M ${startCenterX} ${startCenterY} V ${midX} H ${endCenterX} V ${endCenterY}`;
    return {
      startX: startCenterX,
      startY: startCenterY,
      endX: endCenterX,
      endY: endCenterY,
      d: d
    };

    //    const startX = startShape.x + startShape.width / 2 + 6;
    //    const startY = startShape.y + startShape.height + 6;
    //
    //    const endX = endShape.x + endShape.width / 2 + 6;
    //    const endY = endShape.y + 6;
    //
    //    // Midpoint vertically between source bottom and target top
    //    const midY = startY + (endY - startY) / 2;
    //
    //    // Move to start -> Vertical to midY -> Horizontal to endX -> Vertical to endY
    //    const d = `M ${startX} ${startY} V ${midY} H ${endX} V ${endY}`;
    //
    //    return { d };
  }

  protected handleCircleMouseDown(index: number) {
    this.hoveredCircleShapeIndex.set(index);
  }

  protected handleCircleMouseOut() {
    this.hoveredCircleShapeIndex.set(null);
  }

  protected handleLineClick(e: MouseEvent, menu: Menu, line: LineInfo) {
    e.preventDefault();
    menu.toggle(e);

    setTimeout(() => {
      const menuEl = document.querySelector('.p-menu.p-menu-overlay') as HTMLElement;
      if (menuEl) {
        menuEl.style.position = 'fixed';
        menuEl.style.left = `${e.clientX}px`;
        menuEl.style.top = `${e.clientY}px`;
      }
    });
    this.selectedLineId.set(line.id);
  }

}

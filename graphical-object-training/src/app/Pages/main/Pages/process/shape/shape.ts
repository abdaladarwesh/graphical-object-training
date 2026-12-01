import {Component, computed, input, output, signal} from '@angular/core';

@Component({
  selector: 'app-shape',
  imports: [],
  templateUrl: './shape.html',
  styleUrl: './shape.css',
})
export class Shape {
  circleMouseDownEvent = output<MouseEvent>();
  circleMouseOverEvent = output<MouseEvent>();
  circleMouseOutEvent = output<MouseEvent>()

  shapeInfo = input.required<ShapeInfo>();
  absolute = input<boolean>(true);
  isDisplayShape = input<boolean>(true);

  readonly circleRadius = 6;
  readonly circleSize = this.circleRadius * 2;

  svgWidth  = computed(() => this.shapeInfo().width  + this.shapeInfo().strokeWidth + this.circleSize);
  svgHeight = computed(() => this.shapeInfo().height + this.shapeInfo().strokeWidth + this.circleSize);

  rectX = computed(() => (this.svgWidth()  - this.shapeInfo().width)  / 2);
  rectY = computed(() => (this.svgHeight() - this.shapeInfo().height) / 2);

  isHover = signal<boolean>(false);
}

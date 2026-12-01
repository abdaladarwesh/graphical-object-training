interface ShapeInfo{
  id: string;
  width: number;
  height: number;
  color: string;
  strokeWidth: number;
  strokeColor: string;
  borderRadius: number;
  text: string;

  x:number;
  y:number;
}


interface LineInfo{
  id: string;
  startShapeId: string;
  endShapeId: string;
}
interface WorkflowInfo {
  id: number;
  name: string;
  shapes: ShapeInfo[];
  lines: LineInfo[];
}

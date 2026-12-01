import {CanDeactivateFn} from '@angular/router';
import {Process} from '../../Pages/main/Pages/process/process';

export const unsavedChangesGuard: CanDeactivateFn<Process> = (component) => {
  return component.canDeactivate();
};


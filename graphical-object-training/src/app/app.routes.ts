import {Routes} from '@angular/router';
import {authenticationGuard} from "./Common/Guards/authentication-guard";
import {unsavedChangesGuard} from "./Common/Guards/unsaved-changes-guard";

export const routes: Routes = [
  {
    path: "login",
    loadComponent: () => import("./Pages/login/login").then(c => c.Login)
  },
  {
    path: "main",
    loadComponent: () => import("./Pages/main/main").then(c => c.Main),
    canActivate: [authenticationGuard],
    children: [
      {
        path: "dashboard",
        loadComponent: () => import("./Pages/main/Pages/home/home").then(c => c.Home)
      },
      {
        path: "workflow",
        loadComponent: () => import("./Pages/main/Pages/workflow/workflow").then(c=>c.Workflow)
      },
      {
        path: "process/:id",
        loadComponent: () => import("./Pages/main/Pages/process/process").then(c=>c.Process),
        canDeactivate: [unsavedChangesGuard]
      },
      {path: "**", redirectTo: "dashboard"}
    ]
  },
  {
    path: "**",
    redirectTo: "login"
  }

];

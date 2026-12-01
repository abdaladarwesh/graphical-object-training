import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import {MenuBar} from './Components/menu-bar/menu-bar';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('graphical-object');
}

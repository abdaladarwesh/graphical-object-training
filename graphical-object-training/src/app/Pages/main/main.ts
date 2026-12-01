import { Component } from '@angular/core';
import {MenuBar} from '../../Components/menu-bar/menu-bar';
import {RouterOutlet} from '@angular/router';
import {Footer} from '../../Components/footer/footer';

@Component({
  selector: 'NTG-main',
  imports: [
    MenuBar,
    RouterOutlet,
    Footer
  ],
  templateUrl: './main.html',
  styleUrl: './main.css',
})
export class Main {}

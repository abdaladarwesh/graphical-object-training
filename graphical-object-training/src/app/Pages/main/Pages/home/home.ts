import { Component } from '@angular/core';
import {ButtonDirective, ButtonLabel} from 'primeng/button';

@Component({
  selector: 'NTG-home',
  imports: [
    ButtonDirective,
    ButtonLabel
  ],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {}

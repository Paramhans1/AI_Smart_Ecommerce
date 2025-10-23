import { Directive, ElementRef, Input, OnInit } from '@angular/core';

@Directive({
  selector: '[appLazyLoad]',
  standalone: true
})
export class LazyLoadDirective implements OnInit {
  @Input() appLazyLoad: string = '';

  constructor(private el: ElementRef) {}

  ngOnInit(): void {
    if ('loading' in HTMLImageElement.prototype) {
      this.el.nativeElement.loading = 'lazy';
    }
    
    if (this.appLazyLoad) {
      this.el.nativeElement.src = this.appLazyLoad;
    }
  }
}
import { Component, input } from '@angular/core';

@Component({
  selector: 'app-page-header',
  template: `
    <header class="grid gap-1">
      <p class="m-0 text-xs font-semibold uppercase tracking-wide text-primary">GHSX Cash</p>
      <h1 class="m-0 text-2xl font-semibold text-surface-950 sm:text-3xl">{{ title() }}</h1>
      <p class="m-0 max-w-3xl text-sm leading-6 text-muted-color">{{ description() }}</p>
    </header>
  `,
})
export class PageHeaderComponent {
  readonly title = input.required<string>();
  readonly description = input.required<string>();
}

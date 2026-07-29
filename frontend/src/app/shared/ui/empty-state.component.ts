import { Component, input } from '@angular/core';

@Component({
  selector: 'app-empty-state',
  template: `
    <div class="grid min-h-32 place-items-center rounded-md border border-dashed border-surface-300 bg-surface-50 px-4 py-8 text-center">
      <div class="grid max-w-md gap-1">
        <strong class="text-sm font-semibold text-surface-900">{{ title() }}</strong>
        <span class="text-sm text-muted-color">{{ description() }}</span>
      </div>
    </div>
  `,
})
export class EmptyStateComponent {
  readonly title = input.required<string>();
  readonly description = input.required<string>();
}

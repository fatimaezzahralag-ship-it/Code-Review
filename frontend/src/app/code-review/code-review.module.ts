import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';

import { CodeReviewRoutingModule } from './code-review-routing.module';
import { CodeReviewComponent } from './code-review.component';

@NgModule({
  declarations: [
    CodeReviewComponent
  ],
  imports: [
    CommonModule,
    CodeReviewRoutingModule,
    ReactiveFormsModule,
    FormsModule
  ]
})
export class CodeReviewModule { }

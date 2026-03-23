import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CodeReviewComponent } from './code-review.component';

const routes: Routes = [
  { path: '', component: CodeReviewComponent },
  { path: ':id', component: CodeReviewComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class CodeReviewRoutingModule { }

import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { CodeReviewService } from '../shared/services/code-review.service';

@Component({
  selector: 'app-code-review',
  templateUrl: './code-review.component.html',
  styleUrls: ['./code-review.component.css']
})
export class CodeReviewComponent implements OnInit {
  reviewForm!: FormGroup;
  loading = false;
  reviewing = false;
  error = '';
  result: any = null;
  currentReviewId: string | null = null;
  uploadedFile: File | null = null;
  focusAreas = ['security', 'performance', 'readability', 'maintainability'];

  languages = [
    'python', 'java', 'javascript', 'typescript', 'cpp', 'c', 'csharp',
    'go', 'rust', 'ruby', 'php', 'sql', 'html', 'css', 'json', 'yaml', 'xml'
  ];

  constructor(
    private readonly formBuilder: FormBuilder,
    private readonly codeReviewService: CodeReviewService,
    private readonly route: ActivatedRoute
  ) { }

  ngOnInit(): void {
    this.reviewForm = this.formBuilder.group({
      code: ['', Validators.required],
      language: ['python', Validators.required],
      focusAreas: [[]]
    });

    this.route.params.subscribe(params => {
      if (params['id']) {
        this.loadReviewDetails(params['id']);
      }
    });
  }

  loadReviewDetails(reviewId: string): void {
    this.codeReviewService.getReviewDetails(reviewId).subscribe({
      next: (data) => {
        this.result = data;
        this.currentReviewId = reviewId;
      },
      error: (error) => {
        this.error = 'Failed to load review details';
      }
    });
  }

  get f() { return this.reviewForm.controls; }

  onFileSelected(event: any): void {
    this.uploadedFile = event.target.files[0];
  }

  onFocusAreaChange(area: string, event: Event): void {
    const target = event.target as HTMLInputElement | null;
    if (!target) {
      return;
    }

    const selected = [...(this.f['focusAreas'].value || [])] as string[];
    if (target.checked && !selected.includes(area)) {
      selected.push(area);
    }

    if (!target.checked) {
      const index = selected.indexOf(area);
      if (index >= 0) {
        selected.splice(index, 1);
      }
    }

    this.f['focusAreas'].setValue(selected);
  }

  submitReview(): void {
    if (this.uploadedFile) {
      this.reviewFile();
    } else if (this.reviewForm.valid) {
      this.reviewCode();
    }
  }

  reviewCode(): void {
    this.reviewing = true;
    this.error = '';

    this.codeReviewService.reviewCode(
      this.f['code'].value,
      this.f['language'].value,
      this.f['focusAreas'].value
    ).subscribe({
      next: (data) => {
        this.result = data;
        this.reviewing = false;
      },
      error: (error) => {
        this.error = error.error?.detail || 'Review failed';
        this.reviewing = false;
      }
    });
  }

  reviewFile(): void {
    if (!this.uploadedFile) return;

    this.reviewing = true;
    this.error = '';

    this.codeReviewService.uploadFile(
      this.uploadedFile,
      this.f['language'].value
    ).subscribe({
      next: (data) => {
        this.result = data;
        this.reviewing = false;
        this.uploadedFile = null;
      },
      error: (error) => {
        this.error = error?.error?.message || error?.error?.detail || 'File review failed';
        this.reviewing = false;
      }
    });
  }

  copyToClipboard(text: string): void {
    navigator.clipboard.writeText(text).then(() => {
      alert('Copied to clipboard!');
    });
  }

  downloadResult(): void {
    if (!this.result) return;
    const json = JSON.stringify(this.result, null, 2);
    const blob = new Blob([json], { type: 'application/json' });
    const url = globalThis.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'code-review-result.json';
    a.click();
    globalThis.URL.revokeObjectURL(url);
  }

  getScoreClass(): string {
    if (!this.result) return '';
    const score = this.result.score;
    if (score >= 80) return 'score-excellent';
    if (score >= 60) return 'score-good';
    if (score >= 40) return 'score-fair';
    return 'score-poor';
  }
}

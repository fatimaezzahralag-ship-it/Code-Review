import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CodeReviewService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) { }

  reviewCode(code: string, language: string, focusAreas?: string[]): Observable<any> {
    return this.http.post(`${this.apiUrl}/review/code`, {
      code,
      language,
      focusAreas
    });
  }

  uploadFile(file: File, language?: string): Observable<any> {
    const formData = new FormData();
    formData.append('file', file);
    if (language) {
      formData.append('language', language);
    }
    return this.http.post(`${this.apiUrl}/review/file`, formData);
  }

  getReviewHistory(): Observable<any> {
    return this.http.get(`${this.apiUrl}/review/history`);
  }

  getReviewHistoryPaginated(page: number, size: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/review/history/paginated`, {
      params: { page, size }
    });
  }

  getReviewDetails(reviewId: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/review/${reviewId}`);
  }

  deleteReview(reviewId: string): Observable<any> {
    return this.http.delete(`${this.apiUrl}/review/${reviewId}`);
  }

  postGitHubPRComment(owner: string, repo: string, prNumber: number, comment: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/github/pr/comment`, {
      owner,
      repo,
      pr_number: prNumber,
      comment
    });
  }
}

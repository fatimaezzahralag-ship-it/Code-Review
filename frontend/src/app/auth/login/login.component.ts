import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../shared/services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {
  loginForm!: FormGroup;
  loading = false;
  error = '';
  oauthUrls: any = {};

  constructor(
    private readonly formBuilder: FormBuilder,
    private readonly authService: AuthService,
    private readonly router: Router
  ) { }

  ngOnInit(): void {
    this.loginForm = this.formBuilder.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]]
    });

    this.authService.getOAuth2Urls().subscribe({
      next: (urls) => {
        this.oauthUrls = urls || {};
      },
      error: () => {
        this.oauthUrls = {};
      }
    });
  }

  get f() { return this.loginForm.controls; }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      return;
    }

    this.loading = true;
    this.error = '';

    this.authService.login(this.f['email'].value, this.f['password'].value).subscribe({
      next: () => {
        this.router.navigate(['/dashboard']);
      },
      error: (error) => {
        this.error = error?.error?.message || 'Invalid email or password';
        this.loading = false;
      }
    });
  }

  loginWithGoogle(): void {
    if (this.oauthUrls.google) {
      globalThis.location.href = this.oauthUrls.google;
    }
  }

  loginWithGithub(): void {
    if (this.oauthUrls.github) {
      globalThis.location.href = this.oauthUrls.github;
    }
  }
}

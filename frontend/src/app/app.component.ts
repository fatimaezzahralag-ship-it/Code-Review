import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './shared/services/auth.service';

@Component({
  selector: 'app-root',
  template: `
    <div class="app-container">
      <nav class="navbar">
        <div class="nav-brand">
          <h1>Atelier Code Review</h1>
          <span class="nav-tagline">Precision Intelligence For Elite Engineering</span>
        </div>
        <div class="nav-links" *ngIf="isLoggedIn">
          <a routerLink="/dashboard" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Dashboard</a>
          <a routerLink="/code-review" routerLinkActive="active">Review Code</a>
          <button (click)="logout()" class="logout-btn">Logout</button>
        </div>
      </nav>
      <main>
        <router-outlet></router-outlet>
      </main>
    </div>
  `,
  styles: [`
    .app-container {
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      position: relative;
      isolation: isolate;
    }

    .app-container::before {
      content: '';
      position: fixed;
      inset: 0;
      z-index: -1;
      pointer-events: none;
      background:
        repeating-linear-gradient(
          45deg,
          rgba(214, 178, 110, 0.03),
          rgba(214, 178, 110, 0.03) 8px,
          transparent 8px,
          transparent 16px
        );
    }

    .navbar {
      color: #f7f2e8;
      padding: 1rem clamp(1rem, 2vw, 2rem);
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 1rem;
      background:
        linear-gradient(120deg, rgba(17, 16, 14, 0.96), rgba(31, 27, 20, 0.95));
      border-bottom: 1px solid rgba(214, 178, 110, 0.34);
      box-shadow: 0 10px 28px rgba(0,0,0,0.2);
      backdrop-filter: blur(10px);
    }

    .nav-brand h1 {
      margin: 0;
      font-size: clamp(1.3rem, 2vw, 1.9rem);
      line-height: 1.05;
      color: #f7f2e8;
      font-weight: 600;
      letter-spacing: 0.03em;
    }

    .nav-tagline {
      display: block;
      margin-top: 0.2rem;
      color: rgba(214, 178, 110, 0.9);
      font-size: 0.72rem;
      font-weight: 600;
      letter-spacing: 0.1em;
      text-transform: uppercase;
    }

    .nav-links {
      display: flex;
      gap: 0.75rem;
      align-items: center;
      flex-wrap: wrap;
    }

    .nav-links a {
      color: #f6ebd2;
      text-decoration: none;
      cursor: pointer;
      transition: all 0.22s ease;
      border: 1px solid rgba(214, 178, 110, 0.3);
      background: rgba(255, 255, 255, 0.04);
      border-radius: 999px;
      padding: 0.5rem 1rem;
      font-size: 0.9rem;
      font-weight: 600;
    }

    .nav-links a:hover {
      border-color: rgba(214, 178, 110, 0.9);
      transform: translateY(-1px);
      box-shadow: 0 8px 16px rgba(214, 178, 110, 0.18);
    }

    .nav-links a.active {
      background: linear-gradient(90deg, rgba(214, 178, 110, 0.2), rgba(183, 139, 67, 0.2));
      border-color: rgba(214, 178, 110, 0.95);
      color: #fff6e4;
    }

    .logout-btn {
      background: linear-gradient(135deg, #d6b26e, #b98f49);
      color: #201a12;
      border: 1px solid rgba(214, 178, 110, 0.75);
      padding: 0.5rem 1.1rem;
      border-radius: 999px;
      cursor: pointer;
      transition: transform 0.2s ease, box-shadow 0.2s ease;
      font-weight: 700;
    }

    .logout-btn:hover {
      transform: translateY(-1px);
      box-shadow: 0 8px 16px rgba(183, 139, 67, 0.33);
    }

    main {
      flex: 1;
      padding: clamp(1rem, 2vw, 1.8rem);
      animation: fadeIn 420ms ease;
    }

    @keyframes fadeIn {
      from {
        opacity: 0;
        transform: translateY(6px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }

    @media (max-width: 820px) {
      .navbar {
        flex-direction: column;
        align-items: stretch;
      }

      .nav-links {
        justify-content: flex-start;
      }

      .nav-tagline {
        font-size: 0.68rem;
      }
    }
  `]
})
export class AppComponent {
  isLoggedIn = false;

  constructor(
    private readonly authService: AuthService,
    private readonly router: Router
  ) {
    this.authService.getIsLoggedIn().subscribe(loggedIn => {
      this.isLoggedIn = loggedIn;
    });
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/auth/login']);
  }
}

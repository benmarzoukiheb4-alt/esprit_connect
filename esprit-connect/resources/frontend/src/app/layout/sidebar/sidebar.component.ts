import { Component, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.scss',
})
export class SidebarComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly user = this.auth.user;
  readonly isAdmin = this.auth.isAdmin;
  readonly resourcesLink = computed(() => (this.auth.isAdmin() ? '/admin/resources' : '/user/resources'));

  openMenus: Record<string, boolean> = {};

  toggleMenu(key: string): void {
    this.openMenus[key] = !this.openMenus[key];
  }

  /** Retourne à l'app Social (port 4201). */
  goSocial(path: string = '/feed'): void {
    window.location.href = `http://localhost:4201${path}`;
  }

  getAvatarClass(name: string): string {
    return 'av-' + (name || 'U').charAt(0).toLowerCase();
  }
}

import { bootstrapApplication } from '@angular/platform-browser';
import { Component, signal } from '@angular/core';
import Keycloak from 'keycloak-js';

const keycloak = new Keycloak({
  url: (window as any).__KEYCLOAK_URL__ || 'http://localhost:8081',
  realm: (window as any).__KEYCLOAK_REALM__ || 'dev',
  clientId: (window as any).__KEYCLOAK_CLIENT_ID__ || 'angular-app'
});

async function authFetch(input: RequestInfo, init: RequestInit = {}) {
  if (keycloak.token) {
    init.headers = { ...(init.headers || {}), Authorization: `Bearer ${keycloak.token}` };
  }
  const r = await fetch(input, init);
  return r;
}

@Component({
  selector: 'app-root',
  standalone: true,
  template: `
  <h1>DevOps Fullstack Lab</h1>
  <button (click)="login()">Login</button>
  <button (click)="logout()">Logout</button>
  <button (click)="callPublic()">/api/hello</button>
  <button (click)="callSecure()">/api/me</button>
  <pre>{{resp()}}</pre>
  `
})
class App {
  resp = signal('');
  async login(){ await keycloak.login(); }
  async logout(){ await keycloak.logout(); }
  async callPublic(){ const r = await fetch('/api/hello'); this.resp.set(JSON.stringify(await r.json(), null, 2)); }
  async callSecure(){ if (!keycloak.token) await keycloak.login(); const r = await authFetch('/api/me'); this.resp.set(JSON.stringify(await r.json(), null, 2)); }
  constructor(){ keycloak.init({ onLoad: 'check-sso', pkceMethod:'S256' }).catch(()=>{}); }
}
bootstrapApplication(App);

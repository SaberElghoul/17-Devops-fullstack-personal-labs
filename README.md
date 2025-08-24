# DevOps Fullstack Personal Lab (v4)

Stack complet **Spring Boot + Angular + Postgres** avec **Keycloak OIDC**, **Helm/Skaffold/Kustomize**, et **Prometheus Operator + Grafana**.

## Highlights v4
- Spring Security **Resource Server** branché à **Keycloak** avec **mapping roles → authorities**
- Helm **values** pour configurer **issuer/host/domain** selon env (`values-dev.yaml`, `values-prod.yaml`)
- **Prometheus Operator (kube-prometheus-stack)** + `ServiceMonitor` + dashboards Grafana
- **Ingress NGINX** prêt via Helm dependency (`helm/ingress/`)
- **Kustomize** en alternative à Helm/Skaffold (`kustomize/` overlays `dev` & `prod`)

## Démarrage rapide
### Docker Compose (local)
```bash
cd infra/docker
docker compose up --build
# Front: http://localhost:8080
# API:   http://localhost:8083/api/hello
# Keycloak: http://localhost:8081 (admin/admin) — realm 'dev' importé
```
### Kubernetes via Helm
```bash
# 1) Cluster local
cd infra/k8s/local && ./k3d-setup.sh    # ou ./kind-setup.sh
# 2) Ingress controller (helm dependency)
cd ../../.. && helm dependency update helm/ingress && helm install ingress-nginx helm/ingress -n ingress --create-namespace
# 3) Monitoring (Prom Operator)
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm repo update
helm upgrade --install monitoring prometheus-community/kube-prometheus-stack -n monitoring --create-namespace -f helm/monitoring/values.yaml
kubectl apply -f infra/k8s/observability/servicemonitor-backend.yaml
# 4) App
helm upgrade --install backend ./helm/backend -n dev --create-namespace -f helm/backend/values-dev.yaml
helm upgrade --install frontend ./helm/frontend -n dev -f helm/frontend/values-dev.yaml
kubectl -n dev port-forward svc/frontend 8080:80
```
### Kubernetes via **Kustomize**
```bash
cd kustomize/overlays/dev
kubectl apply -k .
kubectl -n dev port-forward svc/frontend 8080:80
```

> Les charts externes sont référencés (ingress-nginx, kube-prometheus-stack) : utilise `helm dependency update` et `helm repo add` comme indiqué.

Bon jeu ! 🚀

#!/usr/bin/env bash
set -euo pipefail
k3d cluster create devops-lab --agents 1 --port '8080:80@loadbalancer'
docker build -t devops-lab/backend:dev ../../apps/backend-spring
docker build -t devops-lab/frontend:dev ../../apps/frontend-angular
k3d image import devops-lab/backend:dev devops-lab/frontend:dev -c devops-lab
kubectl get nodes -o wide

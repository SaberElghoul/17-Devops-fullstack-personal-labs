#!/usr/bin/env bash
set -euo pipefail
cat <<YAML | kind create cluster --name devops-lab --config -
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4
nodes:
  - role: control-plane
  - role: worker
YAML
docker build -t devops-lab/backend:dev ../../apps/backend-spring
docker build -t devops-lab/frontend:dev ../../apps/frontend-angular
kind load docker-image devops-lab/backend:dev --name devops-lab
kind load docker-image devops-lab/frontend:dev --name devops-lab
kubectl get nodes -o wide

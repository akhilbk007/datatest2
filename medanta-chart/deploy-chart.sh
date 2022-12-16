# Author: Shawn Motley
# Date: Aug  2, 2021
# This is a basic deploy script for all alivecor apps in k8s
# This is NOT intended to be a production level script and should be used with caution

set -e
if [ $# -lt 3 ]; then
  echo "Usage: " $0 " <environment> <blue/green> <region>"
  echo "Example deploy.sh staging green us-east-1"
  exit
fi

unset NAMESPACE
unset ENVIRONMENT
unset REGION
unset APP
unset TAG

export ENVIRONMENT=$1
export CLUSTER_TYPE=$2
export REGION=$3
export TAG=$4
export APP=medanta-service

case $2 in
  blue)
    CLUSTER_NAME=alivecor-$ENVIRONMENT-$REGION
    ;;
  green)
    CLUSTER_NAME=alivecor-$ENVIRONMENT-$REGION-cluster
    ;;
  *)
    echo "Usage: " $0 " <environment> <blue/green> <region>"
    echo "Example deploy.sh staging green us-east-1"
    echo "\n\t WARNING!\t WARNING!\t WARNING!"
    echo "NOTICE!\t MALFORMED - No configuration change was applied!"
    exit 0
esac

NAMESPACE="alivecor-"$ENVIRONMENT-$REGION
CHART_LOCATION=.
# helm secrets upgrade --dry-run staging-kardia --install --namespace alivecor-staging-us-east-1 -f staging.green.us-east-1.values.yaml -f secrets.staging.green.us-east-1.values.yaml .

# this is temp to handle and test team/feature branch env's
if [ $# -gt 3 ]; then
  TAG=$TAG-
fi


# Profile settings
export KUBECONFIG=$HOME/.kube/eksctl/clusters/$CLUSTER_NAME
aws eks --region $REGION update-kubeconfig --name $CLUSTER_NAME
kubectl config set-context --current --namespace=alivecor-$ENVIRONMENT-$REGION

unset DRY_RUN
# export DRY_RUN=--dry-run

# Install / upgrade
helm secrets upgrade $DRY_RUN \
    $TAG$ENVIRONMENT-$APP \
    --install \
    --reset-values \
    --namespace $NAMESPACE \
    --set-string image.pullPolicy=Always \
    -f $ENVIRONMENT.$CLUSTER_TYPE.$REGION.${TAG}values.yaml \
    -f secrets.$ENVIRONMENT.$CLUSTER_TYPE.$REGION.${TAG}values.yaml \
    $CHART_LOCATION

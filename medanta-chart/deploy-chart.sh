# This is a basic deploy script template for deploying app manually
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
export CLUSTER_SUFFIX=

case $REGION in
  ap-south-1)
    CLUSTER_SUFFIX=-$CLUSTER_TYPE
    ;;
  us-west-2)
    CLUSTER_SUFFIX=-$CLUSTER_TYPE
    ;;
  eu-west-1)
    CLUSTER_SUFFIX=-$CLUSTER_TYPE
    ;;
  cn-northwest-1)
    CLUSTER_SUFFIX=-$CLUSTER_TYPE
    ;;
esac

case $ENVIRONMENT in
  development)
    CLUSTER_SUFFIX=-$CLUSTER_TYPE
    ;;
esac

case $CLUSTER_TYPE in
  blue)
    CLUSTER_SUFFIX=
    ;;
  green)
    CLUSTER_SUFFIX=$CLUSTER_SUFFIX-cluster
    ;;
  *)
    echo "Usage: " $0 " <environment> <blue/green> <region>"
    echo "Example deploy.sh staging green us-east-1"
    echo "\n\t WARNING!\t WARNING!\t WARNING!"
    echo "NOTICE!\t MALFORMED - No configuration change was applied!"
    exit 0
esac
CLUSTER_NAME=alivecor-$ENVIRONMENT-$REGION$CLUSTER_SUFFIX

NAMESPACE="alivecor-"$ENVIRONMENT-$REGION
CHART_LOCATION=.
# this is temp to handle and test team/feature branch env's
if [ $# -gt 3 ]; then
  RELEASE_NAME=$TAG-$APP
  VALUES_FILE_PREFIX=$TAG-$ENVIRONMENT.$CLUSTER_TYPE.$REGION.
else
  RELEASE_NAME=$ENVIRONMENT-$APP
  VALUES_FILE_PREFIX=$ENVIRONMENT.$CLUSTER_TYPE.$REGION.
fi


# Profile settings
export KUBECONFIG=$HOME/.kube/eksctl/clusters/$CLUSTER_NAME
aws eks --region $REGION update-kubeconfig --name $CLUSTER_NAME
kubectl config set-context --current --namespace=alivecor-$ENVIRONMENT-$REGION

unset DRY_RUN
#export DRY_RUN=--dry-run

# Install / upgrade
helm secrets upgrade $DRY_RUN \
    $RELEASE_NAME \
    --install \
    --reset-values \
    --namespace $NAMESPACE \
    -f ${VALUES_FILE_PREFIX}values.yaml \
    -f secrets.${VALUES_FILE_PREFIX}values.yaml \
    $CHART_LOCATION

#!/bin/zsh
# This is a basic deploy script template for deploying app manually
# This is NOT intended to be a production level script and should be used with caution

set -e
if [ $# -lt 3 ]; then
  echo "Usage: " $0 " [-admin] <environment> <blue/green> <region>"
  echo "Example deploy.sh staging green us-east-1"
  exit
fi

if [[ $1 = "-admin" ]]; then
  role="admin"
  shift
else
  role=contributor
fi

unset NAMESPACE
unset ENVIRONMENT
unset REGION
unset APP
unset TAG

#TODO: Improve on this in relation to switch script
export APP=medanta-service

export ENVIRONMENT=$1
export CLUSTER_TYPE=$2
export REGION=$3
export TAG=$4


CHART_LOCATION=.
# this is temp to handle and test team/feature branch env's
if [[ -n "$TAG" ]]; then
  RELEASE_NAME="$TAG-$APP"
  VALUES_FILE_PREFIX=$TAG-$ENVIRONMENT.$CLUSTER_TYPE.$REGION.
else
  RELEASE_NAME="$ENVIRONMENT-$APP"
  VALUES_FILE_PREFIX=$ENVIRONMENT.$CLUSTER_TYPE.$REGION.
fi

# This will set the environment based on preferences defined in the common switch file
source switch "$ENVIRONMENT" "$CLUSTER_TYPE" "$REGION" $role

unset DRY_RUN
#export DRY_RUN=--dry-run

# Install / upgrade
# shellcheck disable=SC2086
helm secrets upgrade $DRY_RUN \
    "$RELEASE_NAME" \
    --install \
    --reset-values \
    --namespace $NAMESPACE \
    -f "${VALUES_FILE_PREFIX}"values.yaml \
    -f secrets."${VALUES_FILE_PREFIX}"values.yaml \
    $CHART_LOCATION
